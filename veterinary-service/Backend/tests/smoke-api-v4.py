import urllib.request,urllib.error,base64,json,datetime,time
base='http://127.0.0.1:18083'
passw='PetConnect-demo-2026'
checks=[]
def req(method,path,user=None,body=None,expect=200):
 data=None if body is None else json.dumps(body).encode()
 headers={} if user is None else {'Authorization':'Basic '+base64.b64encode(f'{user}:{passw}'.encode()).decode()}
 if data is not None:headers['Content-Type']='application/json'
 try:
  with urllib.request.urlopen(urllib.request.Request(base+path,data=data,headers=headers,method=method),timeout=15) as r:status=r.status;b=r.read()
 except urllib.error.HTTPError as e:status=e.code;b=e.read()
 assert status==expect,(method,path,user,status,expect,b[:500])
 checks.append(f'{status} {method} {path} {user or "public"}')
 return json.loads(b) if b and b[:1] in (b'{',b'[') else b
def check(x,label):
 assert x,label
 checks.append('PASS '+label)
for i in range(30):
 try:
  if req('GET','/') :break
 except Exception:time.sleep(1)
else:raise RuntimeError('server not ready')
check(b'app-root' in req('GET','/secretariat'),'Secretary SPA route')
check(b'app-root' in req('GET','/admin'),'Admin SPA route')
v=req('GET','/api/veterinaires','owner1')['content'][0]
check(v['email'] and v['ville'] and v['description'],'Profile fields exposed')
s=req('GET','/api/veterinaires/1/disponibilites','owner1')[0]
payload={'disponibiliteId':s['id'],'animalId':'v2-test','nomAnimal':'Test','motif':'Contrôle fictif'}
r=req('POST','/api/rendez-vous','owner1',payload,201)
rid=r['id'];path=f'/api/rendez-vous/{rid}'
check(r['statut']=='EN_ATTENTE','New booking pending')
req('POST','/api/rendez-vous','owner2',payload,409)
req('PATCH',path+'/confirmer','vet1',{},403)
req('PATCH',path+'/confirmer','owner1',{},403)
check(not any(x['id']==rid for x in req('GET','/api/rendez-vous/mine','vet1')),'Pending hidden from veterinarian')
check(any(x['id']==rid for x in req('GET','/api/rendez-vous/mine','secretary')),'Secretary sees pending')
req('GET',path,'vet1',expect=403)
r=req('PATCH',path+'/confirmer','secretary',{})
check(r['statut']=='CONFIRME','Secretary confirms booking')
check(any(x['id']==rid for x in req('GET','/api/rendez-vous/mine','vet1')),'Confirmed appears in veterinarian dashboard')
check(not any(x['id']==rid for x in req('GET','/api/rendez-vous/mine','vet2')),'Other doctor cannot see record')
pub={'veterinaireId':1,'date':r['dateHeure'][:10]}
req('POST','/api/planning/envoyer','vet1',pub,403)
sent=req('POST','/api/planning/envoyer','secretary',pub)
check(any(x['id']==rid and x['planningEnvoyeLe'] for x in sent),'Planning publication persisted')
check(any(x['id']==rid and x['planningEnvoyeLe'] for x in req('GET','/api/rendez-vous/mine','vet1')),'Doctor sees sent planning')
req('GET','/api/historique-medical','secretary',expect=403)
hist=req('GET','/api/historique-medical','owner1')
c=hist[0];cid=c['id']
req('GET',f'/api/consultations/{cid}','secretary',expect=403)
req('GET','/api/admin/statistiques','owner1',expect=403)
req('GET','/api/admin/statistiques','secretary',expect=403)
stats=req('GET','/api/admin/statistiques','admin')
check('avis' not in stats and sum(stats['statuts'].values())==stats['rendezVous'],'Admin aggregates consistent')
nextslot=next(x for x in req('GET','/api/veterinaires/1/disponibilites','owner1') if x['id']!=s['id'])
m=req('PATCH',path+'/reporter','secretary',{'disponibiliteId':nextslot['id']})
check(m['statut']=='EN_ATTENTE' and m['planningEnvoyeLe'] is None,'Rescheduling revokes prior approval/publication')
req('PATCH',path+'/annuler','secretary',{})
check(any(x['id']==nextslot['id'] for x in req('GET','/api/veterinaires/1/disponibilites','owner1')),'Cancellation releases slot')
check(b'app-root' in req('GET','/consultations'),'Consultations SPA route')
spec=req('GET','/v3/api-docs');check(not any('avis' in p or 'notification' in p for p in spec['paths']),'Review and notification endpoints removed')
day=nextslot['date'];rangebody={'date':day,'heureDebut':'06:00','heureFin':'13:30'}
result=req('POST','/api/veterinaires/1/disponibilites/plage','secretary',rangebody,201)
check(result=={'crees':9,'ignores':6},'Range adds nine free slots and preserves six existing slots')
result=req('POST','/api/veterinaires/1/disponibilites/plage','secretary',rangebody,201)
check(result=={'crees':0,'ignores':15},'Range is idempotent')
free=req('GET','/api/veterinaires/1/disponibilites?date='+day,'secretary')
a=next(x for x in free if x['heureDebut'].startswith('06:00'));b=next(x for x in free if x['heureDebut'].startswith('06:30'))
req('PUT','/api/disponibilites/'+str(a['id']),'secretary',{'date':day,'heureDebut':'07:00','heureFin':'07:30'},409)
edited=req('PUT','/api/disponibilites/'+str(a['id']),'secretary',{'date':day,'heureDebut':'15:00','heureFin':'15:30'})
check(edited['heureDebut'].startswith('15:00'),'Secretary edits slot')
req('DELETE','/api/disponibilites/'+str(a['id']),'secretary',expect=204)
check(not any(x['id']==a['id'] for x in req('GET','/api/veterinaires/1/disponibilites?date='+day,'secretary')),'Secretary deletes slot')
p={**payload,'disponibiliteId':b['id'],'utilisateurId':'owner2'}
req('POST','/api/rendez-vous','owner1',p,403)
sr=req('POST','/api/rendez-vous','secretary',p,201)
check(sr['statut']=='CONFIRME' and sr['utilisateurId']=='owner2','Secretary books and confirms for owner')
check(any(x['id']==sr['id'] for x in req('GET','/api/rendez-vous/mine','owner2')),'Owner sees secretary booking')
check(any(x['id']==sr['id'] for x in req('GET','/api/rendez-vous/mine','vet1')),'Vet sees secretary booking')
req('PATCH','/api/rendez-vous/'+str(sr['id'])+'/annuler','owner2',{})
dto={'nom':'Test V4','specialite':'Médecine générale','telephone':'test','adresse':'test','compteId':'vet-test-v4'}
req('POST','/api/veterinaires','secretary',dto,403)
newvet=req('POST','/api/veterinaires','admin',dto,201)
req('PUT','/api/veterinaires/'+str(newvet['id']),'admin',{**dto,'nom':'Test V4 modifié'})
req('DELETE','/api/veterinaires/'+str(newvet['id']),'admin',expect=204)
print('\n'.join(checks));print(f'PASS {len(checks)} checks')
