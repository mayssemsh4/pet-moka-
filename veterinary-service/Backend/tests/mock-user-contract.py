from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
import json
class H(BaseHTTPRequestHandler):
 def do_GET(self):
  if not self.headers.get('Authorization','').startswith('Bearer '): self.send_error(401);return
  try:id=int(self.path.rsplit('/',1)[1])
  except ValueError:self.send_error(404);return
  roles={42:'USER',43:'VETERINARIAN',44:'USER',45:'ADMIN'}
  if id not in roles:self.send_error(404);return
  if id==44:self.send_error(503);return
  b=json.dumps({'id':id,'email':'test@example.invalid','role':roles[id],'enabled':True}).encode()
  self.send_response(200);self.send_header('Content-Type','application/json');self.end_headers();self.wfile.write(b)
ThreadingHTTPServer(('127.0.0.1',18081),H).serve_forever()
