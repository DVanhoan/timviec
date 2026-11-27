"""python scripts.py train | evaluate | audit; original SkillSpan split preserved."""
import hashlib,json,sys
from pathlib import Path
ROOT=Path(__file__).parent
from service.core import features,model

def rows(split):return [json.loads(x) for x in (ROOT/f'data/skillspan/{split}.json').read_text(encoding='utf-8').splitlines() if x]
def spans(tags):
    found=set();start=None
    for i,tag in enumerate(tags+['O']):
        if tag in ('B','O') and start is not None:found.add((start,i));start=None
        if tag in ('B','I') and start is None:start=i
    return found
if __name__=='__main__':
    action=sys.argv[1]
    if action=='train':
        import joblib
        from sklearn_crfsuite import CRF
        data=rows('train');x=[[features(r['tokens'],i) for i in range(len(r['tokens']))] for r in data]
        output={}
        for key in ('tags_skill','tags_knowledge'):
            m=CRF(algorithm='lbfgs',c1=0.1,c2=0.1,max_iterations=100,all_possible_transitions=True)
            m.fit(x,[r[key] for r in data]);output[key]=m
        (ROOT/'models').mkdir(exist_ok=True);joblib.dump(output,ROOT/'models/skillspan.joblib',compress=3)
        print('Trained on',len(data),'original training sentences; dev/test untouched')
    elif action=='evaluate':
        m=model();assert m,'Train the model first'
        report={}
        for split in ('dev','test'):
            data=rows(split);metrics={}
            for key in ('tags_skill','tags_knowledge'):
                tp=pred=gold=0
                for r in data:
                    actual=spans(r[key]);found=spans(m[key].predict_single([features(r['tokens'],i) for i in range(len(r['tokens']))]))
                    tp+=len(actual & found);pred+=len(found);gold+=len(actual)
                p=tp/pred if pred else 0;rec=tp/gold if gold else 0
                metrics[key]={'precision':p,'recall':rec,'f1':2*p*rec/(p+rec) if p+rec else 0}
            report[split]={'sentences':len(data),'metrics':metrics}
        (ROOT/'data/evaluation.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
    elif action=='audit':
        report={}
        for split in ('train','dev','test'):
            p=ROOT/f'data/skillspan/{split}.json';d=rows(split)
            assert all(len(r['tokens'])==len(r['tags_skill'])==len(r['tags_knowledge']) for r in d)
            report[split]={'sentences':len(d),'sha256':hashlib.sha256(p.read_bytes()).hexdigest()}
        p=ROOT/'data/onet_software_skills.csv';report['onet_sha256']=hashlib.sha256(p.read_bytes()).hexdigest()
        (ROOT/'data/audit.json').write_text(json.dumps(report,indent=2));print(report)
