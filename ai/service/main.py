import io,os,secrets,zipfile
from fastapi import FastAPI,Header,Depends,UploadFile,File,HTTPException
from fastapi.concurrency import run_in_threadpool
from pydantic import BaseModel,Field
from pypdf import PdfReader
from .core import extract,rank,model
from . import semantic
app=FastAPI(title='Recruitment AI',version='1.0.0')
@app.on_event('startup')
def warm_up():
    # Loading the embedding model takes tens of seconds; do it in the background at startup
    # so the first recommendation request does not hit Laravel's 35 s timeout.
    import threading
    threading.Thread(target=lambda:__import__('service.semantic',fromlist=['x'])._model(),daemon=True).start()
def auth(x_service_key:str=Header(default='')):
    key=os.getenv('AI_SERVICE_KEY','')
    if not key or not secrets.compare_digest(key,x_service_key):raise HTTPException(401,'Invalid service key')
class Profile(BaseModel):
    skills:list[str]=Field(default_factory=list,max_length=150)
    experience_years:float|None=Field(default=None,ge=0,le=60)
    # CV text, or job title + description + requirements: used for semantic matching.
    text:str=Field(default='',max_length=20000)
def _rank(c:Profile,j:Profile,sem=None):
    return rank(c.model_dump(exclude={'text'}),j.model_dump(exclude={'text'}),sem)
class Match(BaseModel):
    candidate:Profile
    job:Profile
class Text(BaseModel):text:str=Field(min_length=10,max_length=100000)
@app.get('/health')
def health():return {'status':'ok','model_loaded':model() is not None,'embedding_model':semantic.MODEL,'embeddings_loaded':semantic._model.cache_info().currsize>0}
@app.post('/v1/analyze',dependencies=[Depends(auth)])
def analyze(body:Text):return extract(body.text)
@app.post('/v1/match',dependencies=[Depends(auth)])
def matching(body:Match):return _rank(body.candidate,body.job,semantic.similarity(body.candidate.text,body.job.text))
def read_document(data:bytes,name:str):
    ext=name.lower().rsplit('.',1)[-1]
    try:
        if ext=='pdf' and data.startswith(b'%PDF-'):
            reader=PdfReader(io.BytesIO(data))
            if reader.is_encrypted or len(reader.pages)>30:raise HTTPException(422,'PDF encrypted or too many pages')
            text='\n'.join(p.extract_text() or '' for p in reader.pages)
        elif ext=='docx' and data.startswith(b'PK'):
            archive=zipfile.ZipFile(io.BytesIO(data))
            if sum(i.file_size for i in archive.infolist())>20*1024*1024:raise HTTPException(422,'DOCX expanded too large')
            from docx import Document
            doc=Document(io.BytesIO(data))
            text='\n'.join([p.text for p in doc.paragraphs]+[c.text for t in doc.tables for r in t.rows for c in r.cells])
        elif ext=='txt':text=data.decode('utf-8-sig')
        else:raise HTTPException(422,'Expected PDF/DOCX/TXT')
    except HTTPException:raise
    except Exception:raise HTTPException(422,'Cannot read document')
    if not 10<=len(text.strip())<=100000:raise HTTPException(422,'No text extracted or document too large; scanned PDF needs OCR')
    return text
@app.post('/v1/parse',dependencies=[Depends(auth)])
async def parse(file:UploadFile=File(...)):
    data=await file.read(5*1024*1024+1)
    if len(data)>5*1024*1024:raise HTTPException(413,'Maximum 5MB')
    text=await run_in_threadpool(read_document,data,file.filename or '')
    return {'text':text,'analysis':await run_in_threadpool(extract,text)}

class BatchMatch(BaseModel):
    candidate: Profile
    jobs: list[Profile] = Field(max_length=50)
@app.post('/v1/match-batch', dependencies=[Depends(auth)])
def match_batch(body: BatchMatch):
    sims = semantic.similarities(body.candidate.text, [j.text for j in body.jobs])
    return [_rank(body.candidate, job, s) for job, s in zip(body.jobs, sims)]

class CandidateBatch(BaseModel):
    job: Profile
    candidates: list[Profile] = Field(max_length=50)
@app.post('/v1/match-candidates', dependencies=[Depends(auth)])
def match_candidates(body: CandidateBatch):
    """One job against many candidates: talent search for employers (08-recruitment.md, RS-13)."""
    return [_rank(c, body.job, semantic.similarity(c.text, body.job.text)) for c in body.candidates]

# ---- Turn-based AI interviewer (see service/interview.py)
from . import interview
class JobContext(BaseModel):
    title: str = Field(default='', max_length=200)
    description: str = Field(default='', max_length=10000)
    requirements: str = Field(default='', max_length=10000)
    skills: list[str] = Field(default_factory=list, max_length=150)
    experience_years: float | None = Field(default=None, ge=0, le=60)
class CandidateContext(BaseModel):
    skills: list[str] = Field(default_factory=list, max_length=150)
    experience_years: float | None = Field(default=None, ge=0, le=60)
class PlanRequest(BaseModel):
    role: str = Field(min_length=2, max_length=200)
    level: str = Field(max_length=20)
    language: str = Field(pattern='^(vi|en)$')
    count: int = Field(ge=3, le=8)
    job: JobContext | None = None
    candidate: CandidateContext | None = None
class Question(BaseModel):
    group: str
    text: str = Field(max_length=1000)
class HistoryTurn(BaseModel):
    kind: str = Field(pattern='^(main|follow_up)$')
    group: str = 'technical'
    question: str = Field(max_length=1000)
    answer: str = Field(max_length=4000)
class TurnRequest(BaseModel):
    role: str = Field(min_length=2, max_length=200)
    level: str = Field(max_length=20)
    language: str = Field(pattern='^(vi|en)$')
    questions: list[Question] = Field(min_length=1, max_length=8)
    history: list[HistoryTurn] = Field(min_length=1, max_length=30)
    main_index: int = Field(ge=0)
    follow_ups: int = Field(ge=0)
    job: JobContext | None = None
    candidate: CandidateContext | None = None
@app.post('/v1/interview/plan', dependencies=[Depends(auth)])
def interview_plan(body: PlanRequest):
    return interview.plan(body.model_dump())
@app.post('/v1/interview/turn', dependencies=[Depends(auth)])
def interview_turn(body: TurnRequest):
    if body.main_index >= len(body.questions): raise HTTPException(422, 'main_index out of range')
    return interview.turn(body.model_dump())
