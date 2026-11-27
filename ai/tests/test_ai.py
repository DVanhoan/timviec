import os
os.environ.setdefault('EMBEDDINGS','off')  # deterministic and fast; test_semantic.py covers embeddings
os.environ['AI_SERVICE_KEY']='test-key'
from fastapi.testclient import TestClient
from service.main import app
from service.core import extract,rank
client=TestClient(app)
def test_security_and_extract():
    assert client.post('/v1/analyze',json={'text':'Kotlin developer'}).status_code==401
    assert {'Kotlin','Git'} <= set(extract('2 năm kinh nghiệm Kotlin và Git')['skills'])
def test_match():
    result=rank({'skills':['Kotlin','Git'],'experience_years':2},{'skills':['Kotlin','Git'],'experience_years':1})
    assert result['score']>90
    assert rank({'skills':[]},{'skills':[]})['score'] is None
def test_parse():
    x=client.post('/v1/parse',headers={'X-Service-Key':'test-key'},files={'file':('cv.txt',b'Kotlin and Git for Android')})
    assert x.status_code==200
    assert client.post('/v1/parse',headers={'X-Service-Key':'test-key'},files={'file':('bad.pdf',b'bad')}).status_code==422

def test_batch_matches_single_and_rejects_oversized_batch():
    headers={'X-Service-Key':'test-key'}
    candidate={'skills':['Kotlin','Git'],'experience_years':2}
    job={'skills':['Kotlin'],'experience_years':1}
    single=client.post('/v1/match',headers=headers,json={'candidate':candidate,'job':job})
    batch=client.post('/v1/match-batch',headers=headers,json={'candidate':candidate,'jobs':[job]})
    assert single.status_code==batch.status_code==200
    assert batch.json()==[single.json()]
    assert client.post('/v1/match-batch',headers=headers,json={'candidate':candidate,'jobs':[job]*51}).status_code==422

def test_document_limits_and_invalid_text():
    headers={'X-Service-Key':'test-key'}
    assert client.post('/v1/parse',headers=headers,files={'file':('cv.txt',b'x'*(5*1024*1024+1))}).status_code==413
    assert client.post('/v1/parse',headers=headers,files={'file':('cv.txt',b'\xff\xfe\x00')}).status_code==422

SOFT=['Tinh thần đồng đội','Lắng nghe chủ động','Kỹ năng giao tiếp','Lãnh đạo','Làm việc nhóm','Giải quyết vấn đề','Khả năng thích nghi','Quản lý thời gian']
def test_soft_skills_do_not_sink_a_specialist():
    # 08-recruitment.md mục 3: a post listing many soft skills must not bury a candidate who has every technical skill.
    r=rank({'skills':['Docker','Kubernetes','CI/CD','Linux'],'experience_years':3},{'skills':['Docker','Kubernetes','CI/CD','Linux']+SOFT,'experience_years':2})
    assert r['score']>=70
    assert set(r['components'])>={'skills','soft_skills'}
    other=rank({'skills':['Kotlin','Android'],'experience_years':3},{'skills':['Docker','Kubernetes','CI/CD','Linux']+SOFT,'experience_years':2})
    assert other['score']<40
def test_skills_keep_the_job_post_wording():
    # RB-05: the vocabulary maps "Làm việc nhóm" to "Teamwork"; users must still see the Vietnamese label.
    r=rank({'skills':['Docker']},{'skills':['Docker','Làm việc nhóm','Kubernetes']})
    assert r['matched_skills']==['Docker']
    assert r['missing_skills']==['Kubernetes','Làm việc nhóm']  # technical first
def test_employer_names_in_experience_headers_are_not_skills():
    # RB-06
    cv='SKILLS\nKotlin, Git\nEXPERIENCE\nAndroid Developer — Jobspot Labs (2024 – present)\nIntern — Cloudworks (2023)\n'
    skills=extract(cv)['skills']
    assert 'CloudWorks' not in skills
    assert {'Kotlin','Git','Android'}<=set(skills)
def test_common_skills_and_vietnamese_names_are_recognised():
    skills=set(extract('Kỹ năng: HTML, CSS, CI/CD, AWS, Terraform, SEO, Facebook Ads, Content Marketing, Power BI, UI/UX Design, security')['skills'])
    assert {'HTML','CSS','CI/CD','AWS','Terraform','SEO','Facebook Ads','Marketing nội dung','Power BI','Thiết kế UI/UX','Bảo mật'}<=skills
    assert 'Facebook' not in skills  # only the longer "Facebook Ads" counts
def test_match_candidates_scores_each_candidate_against_one_job():
    headers={'X-Service-Key':'test-key'}
    job={'skills':['Docker','Kubernetes'],'experience_years':2}
    r=client.post('/v1/match-candidates',headers=headers,json={'job':job,'candidates':[{'skills':['Docker','Kubernetes'],'experience_years':3},{'skills':['Kotlin'],'experience_years':1}]})
    assert r.status_code==200
    a,b=r.json()
    assert a['score']>b['score'] and a['matched_skills']==['Docker','Kubernetes']
    assert client.post('/v1/match-candidates',headers=headers,json={'job':job,'candidates':[{'skills':[]}]*51}).status_code==422
