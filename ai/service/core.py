import csv, json, os, re, unicodedata
from pathlib import Path
from functools import lru_cache
ROOT=Path(__file__).resolve().parents[1]
def norm(s):return unicodedata.normalize('NFKC',s).casefold().strip()
@lru_cache(maxsize=1)
def vocab():
    terms={}
    path=ROOT/'data/skillspan/../onet_software_skills.csv'
    if path.exists():
        with path.open(encoding='utf-8-sig') as f:
            for row in csv.DictReader(f):
                label=row['Workplace Example'].strip()
                if len(label)>=3:terms[norm(label)]=label
    for canonical,aliases in json.loads((ROOT/'data/aliases.json').read_text(encoding='utf-8')).items():
        for x in [canonical,*aliases]:terms[norm(x)]=canonical
    return terms
# Canonical names the vocabulary gives to soft skills (e.g. "Làm việc nhóm" -> "Teamwork").
SOFT={'teamwork','communication','communication skills','leadership','problem solving','problem-solving','time management',
      'adaptability','active listening','active listener','team player','critical thinking','creativity','responsibility',
      'presentation','negotiation'}
def canonical(x):return vocab().get(norm(x),x)
def is_technical(skill):
    """Tools and technologies (Docker, AWS, CI/CD), not soft skills such as "Làm việc nhóm"."""
    if norm(canonical(skill)) in SOFT:return False
    return norm(skill) in vocab() or (skill.isascii() and len(skill.split())<=3)
# "Android Developer — Cloudworks (2023 – nay)": the part after the separator is an employer, not a skill (RB-06).
_HEADER=re.compile(r'^(.*?)(?:\s+[—–-]\s+|\s+(?:at|tại)\s+|\s*\|\s*)(.*(?:19|20)\d{2}.*)$')
def strip_employers(text):
    return '\n'.join(m.group(1) if (m:=_HEADER.match(line)) else line for line in text.splitlines())
@lru_cache(maxsize=1)
def model():
    path=ROOT/'models/skillspan.joblib'
    if path.exists():
        import joblib
        return joblib.load(path) # Trusted model shipped with the project only.
    return None
def features(tokens,i):
    t=tokens[i]
    f={'word':norm(t),'suffix3':norm(t[-3:]),'upper':t.isupper(),'title':t.istitle(),'digit':t.isdigit(),'bias':1}
    for off in (-2,-1,1,2):f[f'context{off}']=norm(tokens[i+off]) if 0<=i+off<len(tokens) else '__BOUNDARY__'
    return f
def spans(tokens,tags):
    result=[];current=[]
    for token,tag in zip(tokens+[''],tags+['O']):
        if tag in ('B','O') and current:result.append(' '.join(current));current=[]
        if tag in ('B','I'):current.append(token)
    return sorted(set(result))
def extract(text):
    lower=norm(strip_employers(text));found={}
    for term,canonical in vocab().items():
        if re.search(r'(?<![\w+#])'+re.escape(term)+r'(?![\w+#])',lower):
            if not re.search(r'(?:no|not|without|không biết|chưa biết)\s+'+re.escape(term),lower):found[term]=canonical
    # "facebook ads" also contains the separate term "facebook": keep only the longer match.
    inside=lambda t,u:t!=u and re.search(r'(?<![\w+#])'+re.escape(t)+r'(?![\w+#])',u)
    skills={c for t,c in found.items() if not any(inside(t,u) and found[u]!=c for u in found)}
    tokens=re.findall(r'\w+(?:[+#.-]\w+)*|[^\w\s]',text)[:6000]
    m=model()
    skill_spans=spans(tokens,m['tags_skill'].predict_single([features(tokens,i) for i in range(len(tokens))])) if m and tokens else []
    years=[int(x) for x in re.findall(r'(\d{1,2})\+?\s*(?:years?|năm)\s*(?:of\s*)?(?:experience|kinh nghiệm)',text,re.I)]
    return {'skills':sorted(skills),'experience_years':min(60,max(years)) if years else None,'skill_spans':skill_spans,'extractor':'skillspan-crf+onet' if m else 'onet-aliases','warnings':['Vui lòng kiểm tra và sửa kết quả trích xuất trước khi dùng.']}
def rank(candidate,job,semantic=None):
    """semantic: calibrated 0..1 CV/job text similarity from service.semantic, or None."""
    have={norm(canonical(x)) for x in candidate['skills']}
    # Keyed by canonical name, labelled the way the job post writes the skill (RB-05).
    required={norm(canonical(x)):x for x in job['skills']}
    tech={k for k,label in required.items() if is_technical(label)}
    soft=set(required)-tech
    order=lambda keys:sorted((required[k] for k in keys),key=lambda x:(not is_technical(x),norm(x)))
    matched=order(required.keys()&have);missing=order(required.keys()-have)
    parts={}
    # Soft skills are scored apart so a post listing many of them cannot sink a strong specialist (08, mục 3).
    if tech:parts['skills']={'value':len(tech&have)/len(tech),'weight':0.55}
    if soft:parts['soft_skills']={'value':len(soft&have)/len(soft),'weight':0.10}
    years=candidate.get('experience_years');minimum=job.get('experience_years')
    if years is not None and minimum is not None and minimum>0:parts['experience']={'value':min(1,years/minimum),'weight':0.15}
    core=tech or set(required)
    if core and have:
        from sklearn.feature_extraction.text import HashingVectorizer
        from sklearn.metrics.pairwise import cosine_similarity
        texts=[' '.join(sorted(have)),' '.join(sorted(core))]
        vec=HashingVectorizer(analyzer='char_wb',ngram_range=(3,5),n_features=4096,alternate_sign=False).transform(texts)
        parts['lexical']={'value':float(cosine_similarity(vec[0],vec[1])[0,0]),'weight':0.20}
    # Meaning of the CV vs the post, beyond skill names (08-recruitment.md, mục 3).
    if semantic is not None:parts['semantic']={'value':round(float(semantic),4),'weight':0.25}
    total=sum(v['weight'] for v in parts.values())
    return {'score':round(100*sum(v['value']*v['weight'] for v in parts.values())/total,1) if total else None,'matched_skills':matched,'missing_skills':missing,'components':parts,'engine':'hybrid-semantic' if semantic is not None else 'lexical','warnings':['Không đủ dữ liệu để tính điểm.'] if not total else [],'explanation':'Điểm xếp hạng có giải thích, không phải xác suất trúng tuyển. Không dùng tên, tuổi, giới tính hoặc liên hệ.'}
