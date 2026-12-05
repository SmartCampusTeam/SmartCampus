// Tests destructifs réservés à une instance de démonstration fraîche.
import assert from 'node:assert/strict';
const base=process.env.SMARTCAMPUS_TEST_URL||'http://127.0.0.1:8082';
const password=process.env.SMARTCAMPUS_DEMO_PASSWORD;
if(!password){console.error('Definir SMARTCAMPUS_DEMO_PASSWORD avant le test.');process.exit(1);}
const url=new URL(base); if(!['localhost','127.0.0.1','[::1]'].includes(url.hostname)){throw new Error('Tests autorises uniquement sur localhost.');}
let passed=0;
async function check(name,path,status,{method='GET',body,token}={}){
 const headers={}; if(body!==undefined)headers['Content-Type']='application/json';if(token)headers.Authorization=`Bearer ${token}`;
 const r=await fetch(`${base.replace(/\/$/,'')}/api${path}`,{method,headers,body:body===undefined?undefined:JSON.stringify(body),signal:AbortSignal.timeout(10000)});
 assert.equal(r.status,status,`${name}: attendu ${status}, obtenu ${r.status}`);
 const raw=await r.text();let data;try{data=JSON.parse(raw)}catch{data=raw}
 passed++; console.log(`OK ${passed} - ${name} (${status})`);return data;
}
const login=(email,pw=password,status=200)=>check(`Connexion ${email}`, '/auth/login',status,{method:'POST',body:{email,password:pw}});
try{
 const admin=await login('admin@smartcampus.local');assert.equal(admin.role,'ADMIN');
 const teacher=await login('enseignant@smartcampus.local');assert.equal(teacher.role,'ENSEIGNANT');
 const student=await login('etudiant@smartcampus.local');assert.equal(student.role,'ETUDIANT_RESPONSABLE');
 await login('admin@smartcampus.local','incorrect',401);
 for(const [s,own] of [[admin,'admin'],[teacher,'enseignant'],[student,'etudiant']]){
  await check(`Profil ${s.role}`,'/auth/me',200,{token:s.token});
  for(const path of ['admin','enseignant','etudiant'])await check(`${s.role} → ${path}`,`/${path}/check`,path===own?200:403,{token:s.token});
 }
 await check('Sans jeton','/admin/users',401);await check('Jeton invalide','/admin/users',401,{token:'invalid.jwt.token'});
 const token=admin.token;
 const users=await check('Liste des comptes','/admin/users',200,{token});assert.ok(Array.isArray(users));assert.ok(users.every(u=>!('passwordHash' in u)&&!('password' in u)));
 const email=`test-${Date.now()}@smartcampus.local`,newPassword='TestLocal-2026!';
 const body={fullName:'Test API',email,password:newPassword,role:'ENSEIGNANT'};
 const created=await check('Creation compte','/admin/users',201,{token,method:'POST',body});assert.ok(created.id);assert.ok(!('passwordHash' in created));
 await check('Email en double','/admin/users',409,{token,method:'POST',body});
 const newUser=await login(email,newPassword);
 await check('Desactivation',`/admin/users/${created.id}/status`,200,{token,method:'PATCH',body:{active:false}});
 await login(email,newPassword,401);
 await check('Ancien JWT compte desactive','/auth/me',401,{token:newUser.token});
 await check('Reactivation',`/admin/users/${created.id}/status`,200,{token,method:'PATCH',body:{active:true}});
 await check('Enseignant interdit administration','/admin/users',403,{token:teacher.token});
 const reservations=await check('Liste reservations','/admin/reservations',200,{token});const pending=reservations.filter(r=>r.status==='PENDING');assert.ok(pending.length>=2,'Redemarrer le backend local-demo pour retrouver les deux demandes en attente.');
 for(const [r,decision,expected] of [[pending[0],'approve','APPROVED'],[pending[1],'reject','REJECTED']]){
  const changed=await check(decision,`/admin/reservations/${r.id}/${decision}`,200,{token,method:'PATCH'});assert.equal(changed.status,expected);
  await check('Double traitement',`/admin/reservations/${r.id}/${decision}`,409,{token,method:'PATCH'});
 }
 const rooms=await check('Salles','/admin/rooms',200,{token});assert.ok(rooms.length>0);
 const date=new Date(Date.now()+7*86400000).toISOString().slice(0,10);
 const request={roomId:rooms[0].id,date,startTime:'13:00',endTime:'14:00',participants:1,reason:'Test reservation admin'};
 await check('Reservation admin interdite enseignant','/admin/reservations',403,{method:'POST',token:teacher.token,body:request});
 const booking=await check('Reservation admin','/admin/reservations',201,{method:'POST',token,body:request});assert.equal(booking.status,'PENDING');
 await check('Confirmer reservation admin',`/admin/reservations/${booking.id}/approve`,200,{method:'PATCH',token});
 await check('Conflit horaire','/admin/reservations',409,{method:'POST',token,body:request});
 const d=await check('Dashboard' ,'/admin/dashboard',200,{token});assert.equal(d.totalReservations,d.pending+d.approved+d.rejected);
 console.log(`\n${passed} requetes controlees avec succes.`);
}catch(e){console.error(`ECHEC apres ${passed} controles : ${e.message}`);process.exitCode=1;}
