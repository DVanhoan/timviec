"""Run the real workflow: candidate via mobile API, employer via web portal. Creates smoke-* demo records."""
import json
import os
import re
import time
import uuid
from http.cookiejar import CookieJar
from urllib.error import HTTPError
from urllib.parse import urlencode
from urllib.request import HTTPCookieProcessor, Request, build_opener, urlopen

BASE = os.environ.get('BACKEND_URL', 'http://127.0.0.1:8000/api').rstrip('/')
WEB = BASE.removesuffix('/api')

def request(path, method='GET', body=None, token=None, status=200, content_type=None, binary=False):
    headers = {'Accept': 'application/json'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    if body is not None:
        headers['Content-Type'] = content_type or 'application/json'
        if not isinstance(body, bytes):
            body = json.dumps(body).encode()
    try:
        with urlopen(Request(BASE+'/'+path, data=body, headers=headers, method=method), timeout=45) as response:
            actual, data = response.status, response.read()
    except HTTPError as error:
        actual, data = error.code, error.read()
    assert actual == status, f'{method} {path}: expected {status}, got {actual}: {data[:500]!r}'
    return data if binary else json.loads(data) if data else None

class Portal:
    """Browser-like session for the Blade portal: cookies, CSRF token, followed redirects."""
    def __init__(self):
        self.opener = build_opener(HTTPCookieProcessor(CookieJar()))
        self.token = None

    def get(self, path, binary=False):
        with self.opener.open(WEB+path, timeout=45) as response:
            data = response.read()
            if not binary:
                match = re.search(rb'name="_token" value="([^"]+)"|name="csrf-token" content="([^"]+)"', data)
                if match:
                    self.token = (match.group(1) or match.group(2)).decode()
            return response.geturl(), (data if binary else data.decode())

    def post(self, path, fields=None, method=None):
        fields = dict(fields or {}, _token=self.token)
        if method:
            fields['_method'] = method
        data = urlencode(fields, doseq=True).encode()
        try:
            with self.opener.open(Request(WEB+path, data=data, method='POST'), timeout=45) as response:
                html = response.read().decode()
                url = response.geturl()
        except HTTPError as error:
            raise AssertionError(f'POST {path}: {error.code} {error.read()[:500]!r}')
        assert 'class="alert err"' not in html, f'POST {path} rejected: ' + re.sub(r'\s+', ' ', html)[:800]
        self.get(url.removeprefix(WEB))
        return url, html

def main():
    suffix = uuid.uuid4().hex[:12]
    candidate = request('register', 'POST', {
        'name': 'Smoke candidate', 'email': f'smoke-candidate-{suffix}@example.test',
        'password': 'Smoke-Test-Password-123!'}, status=201)['token']

    employer = Portal()
    employer.get('/register')
    url, _ = employer.post('/register', {
        'name': 'Smoke employer', 'company_name': 'Smoke Company '+suffix,
        'email': f'smoke-employer-{suffix}@example.test',
        'password': 'Smoke-Test-Password-123!', 'password_confirmation': 'Smoke-Test-Password-123!'})
    assert url.endswith('/employer/company'), url
    request('login', 'POST', {'email': f'smoke-employer-{suffix}@example.test',
                              'password': 'Smoke-Test-Password-123!'}, status=403)
    employer.get('/employer/jobs/create')
    url, _ = employer.post('/employer/jobs', {
        'title': 'Kotlin Engineer '+suffix, 'description': 'Develop Android apps using Kotlin and Git.',
        'skills': 'Kotlin, Git', 'location': 'Da Nang', 'workplace': 'remote', 'level': 'Junior',
        'employment_type': 'full_time', 'experience_years': '1', 'salary_min': '15000000',
        'salary_max': '25000000', 'currency': 'VND', 'category': 'Technology', 'is_active': '1'})
    job_id = int(re.search(r'/employer/jobs/(\d+)/applicants', url).group(1))

    jobs = request('jobs?q='+suffix+'&workplace=remote', token=candidate)
    assert any(item['id'] == job_id for item in jobs['data'])
    employer_id = request(f'jobs/{job_id}', token=candidate)['company']['user_id']
    boundary = 'jobspot'+uuid.uuid4().hex
    text = 'Candidate CV\n2 years of experience developing Android applications using Kotlin and Git.\n'
    file = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="smoke-cv.txt"\r\n'
            f'Content-Type: text/plain\r\n\r\n{text}\r\n--{boundary}--\r\n').encode()
    cv = request('resumes', 'POST', file, candidate, 202, 'multipart/form-data; boundary='+boundary)
    for _ in range(60):
        parsed = request(f'resumes/{cv["id"]}', token=candidate)
        if parsed['status'] in ('ready', 'failed'):
            break
        time.sleep(0.5)
    assert parsed['status'] == 'ready', parsed
    assert 'Kotlin' in parsed['analysis']['skills']
    request(f'resumes/{cv["id"]}/select', 'POST', token=candidate)
    score = request(f'jobs/{job_id}/match', token=candidate)
    assert score['score'] >= 90, score
    assert any(item['job']['id'] == job_id for item in request('recommendations', token=candidate))
    application = request(f'jobs/{job_id}/apply', 'POST', {'cover_letter': 'I build Android apps.'}, candidate, 201)
    request(f'jobs/{job_id}/apply', 'POST', token=candidate, status=409)

    _, html = employer.get(f'/employer/jobs/{job_id}/applicants')
    assert 'Smoke candidate' in html
    _, data = employer.get(f'/employer/applications/{application["id"]}/resume', binary=True)
    assert data.decode() == text

    chat = request('conversations', 'POST', {'user_id': employer_id}, candidate)
    request(f'conversations/{chat["id"]}/messages', 'POST', {'body': 'My CV', 'resume_id': cv['id']}, candidate, 201)
    _, html = employer.get(f'/employer/conversations/{chat["id"]}')
    assert 'smoke-cv.txt' in html
    request(f'conversations/{chat["id"]}', 'DELETE', token=candidate, status=204)
    assert all(item['id'] != chat['id'] for item in request('conversations', token=candidate))
    employer.post(f'/employer/conversations/{chat["id"]}/messages', {'body': 'Thank you for applying.'})
    assert any(item['id'] == chat['id'] for item in request('conversations', token=candidate))

    employer.get(f'/employer/applications/{application["id"]}')
    employer.post(f'/employer/applications/{application["id"]}', {'status': 'shortlisted'}, method='PATCH')
    assert request(f'applications/{application["id"]}', token=candidate)['status'] == 'shortlisted'
    assert len(request('notifications', token=candidate)['data']) >= 3
    post = request('posts', 'POST', {'title': 'Career notes', 'body': 'Learn Kotlin and Git.'}, candidate, 201)
    request(f'posts/{post["id"]}/like', 'PUT', {'liked': True}, candidate)
    assert request(f'posts/{post["id"]}', token=candidate)['likes_count'] == 1
    print('PASS: candidate API register -> employer web register/job -> upload CV -> database queue -> real AI -> '
          'match/recommend -> apply/duplicate -> web applicants/download/review -> chat/archive/restore -> '
          'notifications -> post/like', flush=True)
    print(f'CV status: ready; match score: {score["score"]}', flush=True)

if __name__ == '__main__':
    main()
