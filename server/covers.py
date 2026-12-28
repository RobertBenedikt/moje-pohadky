"""Small fixed-purpose TMDB lookup service. Never log queries or credentials."""
import collections
import http.server
import json
import os
import pathlib
import re
import threading
import time
import unicodedata
import urllib.error
import urllib.parse
import urllib.request

def normal(value):
    return ' '.join(re.findall(r'[^\W_]+', ''.join(
        c for c in unicodedata.normalize('NFKD', value.casefold())
        if not unicodedata.combining(c))))

class Direct(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None

def fetch(path, **params):
    params.update(language='cs-CZ')
    url = 'https://api.themoviedb.org/3/' + path + '?' + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={'Authorization': 'Bearer '+TOKEN,
                                              'Accept': 'application/json'})
    try:
        with urllib.request.build_opener(Direct).open(req, timeout=6) as res:
            return json.loads(res.read(1024*1024))
    except urllib.error.HTTPError as ex:
        if ex.code == 404:
            return {}
        raise

def lookup(query, get=fetch):
    query = re.sub(r'[._]+', ' ', query).strip()
    ep = re.search(r'(?i)\bS(\d{1,2})\s*E(\d{1,3})\b', query)
    if ep:
        query = query[:ep.start()].strip(' -')
    year = re.search(r'\s+[(\[]?((?:19|20)\d\d)[)\]]?$', query)
    if year:
        query = query[:year.start()].strip()
    title = normal(query)
    if not title or re.fullmatch(r'(?:video|vid|img|dsc|mov)\s*\d+', title):
        return None
    data = get('search/tv' if ep else 'search/multi',query=query,include_adult='false')
    hits = []
    for row in data.get('results', []):
        kind = 'tv' if ep else row.get('media_type')
        if kind not in ('movie','tv') or row.get('adult') or not isinstance(row.get('id'),int):
            continue
        if not any(normal(row.get(k) or '')==title for k in ('title','original_title','name','original_name')):
            continue
        if year and (row.get('release_date') or row.get('first_air_date') or '')[:4]!=year[1]:
            continue
        hits.append(row)
    if len(hits)!=1 or data.get('total_pages',1)>1:
        return None
    row=hits[0]
    if ep:
        detail=get(f"tv/{row['id']}/season/{int(ep[1])}/episode/{int(ep[2])}")
        path=detail.get('still_path')
    else:
        path=row.get('backdrop_path') or row.get('poster_path')
    return path if path and re.fullmatch(r'/[A-Za-z0-9_-]{1,100}\.jpg',path) else None

def choices(query, get=fetch):
    """Offer up to six titles with landscape and portrait alternatives."""
    query = re.sub(r'[._]+', ' ', query).strip()
    result = []
    seen = set()
    def add(label,path):
        if isinstance(path,str) and re.fullmatch(r'/[A-Za-z0-9_-]{1,100}\.jpg',path) and path not in seen:
            result.append(dict(label=label[:180],path=path))
            seen.add(path)
    ep = re.search(r'(?i)\bS(\d{1,2})\s*E(\d{1,3})\b',query)
    if ep:
        add(query+' · díl',lookup(query,get))
        query=query[:ep.start()].strip(' -')
    year=re.search(r'\s+[(\[]?((?:19|20)\d\d)[)\]]?$',query)
    if year:
        query=query[:year.start()].strip()
    if not query:
        return result
    count=0
    for row in get('search/multi',query=query,include_adult='false').get('results',[]):
        kind=row.get('media_type')
        if kind not in ('movie','tv') or row.get('adult'):
            continue
        name=row.get('title') or row.get('name')
        date=(row.get('release_date') or row.get('first_air_date') or '')[:4]
        if not name or (year and date!=year[1]):
            continue
        label=' · '.join(filter(None,[name,date,'film' if kind=='movie' else 'seriál']))
        before=len(result)
        add(label,row.get('backdrop_path'))
        add(label,row.get('poster_path'))
        if len(result)>before:
            count+=1
        if count>=6:
            break
    return result

lock=threading.Lock()
recent=collections.deque()
workers=threading.BoundedSemaphore(4)

class Handler(http.server.BaseHTTPRequestHandler):
    def log_message(self,*args):
        pass
    def setup(self):
        super().setup()
        self.connection.settimeout(8)
    def reply(self,status,body=b''):
        self.send_response(status)
        self.send_header('Content-Type','text/plain; charset=utf-8')
        self.send_header('Cache-Control','no-store')
        self.send_header('Content-Length',str(len(body)))
        self.end_headers()
        self.wfile.write(body)
    def do_POST(self):
        if self.path not in ('/lookup','/choices') or self.headers.get('Content-Type','').split(';')[0]!='text/plain':
            return self.reply(400)
        try:
            n=int(self.headers.get('Content-Length','0'))
            if not 0<n<=512:
                return self.reply(400)
            query=self.rfile.read(n).decode().strip()
            if not query or len(query)>150 or any(c in query for c in '/\\\r\n\0'):
                return self.reply(400)
        except ValueError:
            return self.reply(400)
        now=time.monotonic()
        client=self.headers.get('X-Pohadky-IP','local')
        with lock:
            while recent and recent[0][0]<now-60:
                recent.popleft()
            if len(recent)>=240 or sum(ip==client for _,ip in recent)>=70 or not workers.acquire(False):
                return self.reply(429)
            recent.append((now,client))
        try:
            if self.path=='/choices':
                return self.reply(200,json.dumps(choices(query),ensure_ascii=False).encode())
            path=lookup(query)
        except Exception:
            return self.reply(503)
        finally:
            workers.release()
        self.reply(200,path.encode()) if path else self.reply(204)

if __name__=='__main__':
    TOKEN=(pathlib.Path(os.environ['CREDENTIALS_DIRECTORY'])/'tmdb').read_text().strip()
    http.server.ThreadingHTTPServer(('127.0.0.1',18239),Handler).serve_forever()
