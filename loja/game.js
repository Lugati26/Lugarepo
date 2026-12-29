// Rrjedha e lojës
import {lugati} from './lugati.js';
import {zekri} from './zekri.js';
import {telefoni} from './telefoni.js';
import {cifti,kapela,duart,mbajtja,kapja,qortimi,tregimi,trupi,veshet,perDore,LIVE,FEM,FF} from './cifti.js';
import {hapat} from './hapat.js';
import * as T from 'three';
import {Actor,getBin,parse,loadAnims,Q,texList,packed,unpack,U} from './human.js';
import {World,THEMES,CD,KZ} from './world.js';
import {Sound} from './snd.js';
import {H,SIGN,Z,MD,MS,DYTI,VEQ,VET,N0,NP,VE,AF,KRAHET,FSHEH,VK,FUND,radha,gjasa,perziej,fara,veshtirsia} from './rregulla.js';
import {fleta,fytyra,merrFytyrat} from './njerez.js';
import {drita,mkOps,mkVendos,mkKu} from './drita.js';
import {brenda} from './brenda.js';
import {jehona,zeri as zeriPas} from './jehona.js';
import {terri} from './terri.js';
import {korridori} from './korridori.js';
import {perfundimi} from './fundet.js';
const $=i=>document.getElementById(i),rnd=(a,b)=>a+Math.random()*(b-a),pick=a=>a[Math.random()*a.length|0],cl=(x,a,b)=>x<a?a:x>b?b:x,V=(x,y,z)=>new T.Vector3(x,y,z);
const TOPIC={who:['q1','q1b'],what:['q2','q2b'],bite:['q3','q3b']};for(const k of['di','ma','ve','fr','sh','ha','du','nu','ps','zh','ku','fy'])TOPIC[k]=['q_'+k];
// pyetjet: zgjidhen ato që janë bërë më pak, që të mos përsëriten as mes njerëzve, as mes lojërave
let QH={n:{},p:{},l:[]};try{const q=JSON.parse(localStorage.getItem('lugatiQ'));if(q&&q.n&&q.p&&Array.isArray(q.l))QH=q}catch{}
function questions(id){const R=G.dita&&fara(G.dita+id),sc=k=>R?R():(QH.n[k]||0)+(QH.l.includes(k)?1.5:0)+((QH.p[id]||[]).includes(k)?2:0)+Math.random();return Object.keys(TOPIC).filter(k=>S.line(id,k)&&(id=='zekri'||S.line(id,'z'+k))).map(k=>[sc(k),k]).sort((a,b)=>a[0]-b[0]).slice(0,ve().pyet+(ka('genci')?2:0)).map(x=>({k:x[1],q:R?TOPIC[x[1]][R()*TOPIC[x[1]].length|0]:pick(TOPIC[x[1]])}))}
function asks(id,k,first){QH.n[k]=(QH.n[k]||0)+1;if(first){QH.l=[];QH.p[id]=[]}QH.l.push(k);QH.p[id].push(k);try{localStorage.setItem('lugatiQ',JSON.stringify(QH))}catch{}}
// gjendja e një loje: ve vështirësia, saved kush është në lift, shk kush ka zbritur nga shkallët, jashte kush ka mbetur prapa derës, h si shkoi çdo kat,
// bat bateria, kuti ndihma e parë, inf të kafshuarit brenda {i0 kati ku hyri, st sa ka ndryshuar, di a e di lojtari}, nx kush zbret në katin tjetër, sher të shëruarit, nxj të kafshuarit që i nxori lojtari
const G0=(v=veshtirsia())=>({i:0,saved:[],lost:0,hp:100,killed:0,ve:v,shk:[],jashte:[],h:'',pye:0,bat:100,kuti:v=='lehte'?1:0,inf:{},nx:[],sher:[],nxj:[],fal:[]});
const ve=()=>VE[G.ve]||VE.normal,ka=id=>!!G.saved?.includes(id),sa=k=>G.saved.filter(id=>AF[id]?.[0]==k).length,vend=()=>ve().vend+(ka('zekri')?1:0)+(G.vp||0),emri=id=>H[id][0],lidh=L=>L.length<2?L.join(''):L.slice(0,-1).join(', ')+' dhe '+L.at(-1);
const S=new Sound(),geoC=new Map();let W,D=null,BR=null,TR=null,JH=null,KR=null,FN=null,G={},run=0,cur=null,shok=[],ins=[],act={},best=null,near=0,last=performance.now(),me=null;const movers=new Set();
try{best=JSON.parse(localStorage.getItem('zbritja2')||'null');if(!(best&&best.n>=0))best=null}catch{}const save=()=>{try{localStorage.setItem('zbritja2',JSON.stringify(best))}catch{}};
// kati i fundit i ruajtur mbetet edhe nëse mbyllet faqja
const CK='zbritjaCP',putCP=c=>{try{c?localStorage.setItem(CK,JSON.stringify(c)):localStorage.removeItem(CK)}catch{}},getCP=()=>{try{const c=JSON.parse((localStorage.getItem(CK)||'null').replaceAll('"rrustemi"','"strategi"'));return c&&c.i>0&&c.i<N0&&Array.isArray(c.saved)&&c.saved.every(x=>H[x])&&c.deck.length==N0&&c.deck.every(e=>e.k=='D'||(/[BJ]/.test(e.k)?Z:H)[e.id])?c:null}catch{return null}};
// nëse telefoni e mbyll faqen në mes të lojës (pak memorie), tri ditët tjera loja niset me pamje më të lehtë
const kuj=(m,k,v)=>{try{if(v===undefined)return m[k];v===null?delete m[k]:m[k]=v}catch{}},ss=()=>{try{return sessionStorage}catch{return{}}},ls=()=>{try{return localStorage}catch{return{}}},gjalle=v=>kuj(ss(),'lugatiP',v?1:null),lehteso=()=>kuj(ls(),'lugatiLehte',Date.now());
if(kuj(ss(),'lugatiP'))lehteso();gjalle(0);addEventListener('pagehide',()=>gjalle(0));
// ekrani i telefonit nuk fiket sa po luhet
let zgj=null;const zgjuar=v=>{if(!v){zgj?.then(l=>l.release()).catch(()=>{});zgj=null}else if(!zgj&&!document.hidden&&navigator.wakeLock){const p=zgj=navigator.wakeLock.request('screen').then(l=>{l.addEventListener('release',()=>{if(zgj===p)zgj=null});return l});p.catch(()=>{if(zgj===p)zgj=null})}};
class Stop extends Error{}
const sleep=(s,r=run)=>new Promise((ok,no)=>{let t=0;movers.add(function f(dt){if(r!==run){movers.delete(f);no(new Stop);return}t+=dt;if(t>=s){movers.delete(f);ok()}})});
const until=(fn,r=run)=>new Promise((ok,no)=>{movers.add(function f(dt){if(r!==run){movers.delete(f);no(new Stop);return}let v;try{v=fn(dt)}catch(e){movers.delete(f);no(e);return}if(v){movers.delete(f);ok(v)}})});
// kur interneti këputet në mes të lojës, lifti pret dhe provon prapë
async function prov(f,r){for(let i=0;;i++)try{return await f()}catch(x){if(x instanceof Stop||i>7&&navigator.onLine!==false)throw x;chk(r);console.warn(x);tip('Interneti u ndërpre. Po provoj prapë…',4);await new Promise(o=>setTimeout(o,2500));chk(r)}}
const chk=r=>{if(r!==run)throw new Stop},pas=async(p,r=run)=>{const v=await p;chk(r);return v}; // pas: pret, dhe ndalet nëse loja ka ndërruar ndërkohë
function sub(who,txt,s=3.4){const e=$('sub');e.textContent='';if(who){const b=document.createElement('b');b.textContent=who;e.append(b)}e.append(txt.replaceAll('...','…'));e.classList.add('on');sub.t=s}
function tip(t,s=5.4){$('tip').textContent=t;$('tip').classList.add('on');tip.t=s}
function hud(){$('kat').textContent=G.floor??'';$('shp').textContent=G.saved.length;$('cap').textContent='/ '+vend();$('lif').classList.toggle('plot',G.saved.length>=vend());const h=Math.max(0,G.hp);$('hpb').style.width=h+'%';$('hpb').classList.toggle('low',h<40);$('hpt').textContent=Math.round(h)+'%'}
const btn=m=>{for(const k of['ask','let','shut'])$(k).hidden=!m.includes(k);$('acts').hidden=!m.length},buzz=v=>{try{navigator.vibrate?.(v)}catch{}};
// pyetje e shpejtë me butona: L [[çelësi, teksti, i kuq]]; kur kalon koha merret përgjigjja def
function zgjidh(L,sek,def,tick,mx=sek){const z=$('zgj');let k=null,t=0;z.replaceChildren(...L.filter(Boolean).map(([id,x,kq])=>{const b=document.createElement('button');b.textContent=x;b.dataset.k=id;if(kq)b.className='kq';b.onclick=()=>k=id;return b}));z.hidden=false;
  return until(dt=>{t+=dt;tick?.(dt);z.style.setProperty('--k',Math.max(0,100*(sek-t)/mx)+'%');return k||(t>sek&&def)}).finally(()=>{z.hidden=true;z.replaceChildren()})}
// ---------- aktorët
const geo=id=>{let g=geoC.get(id);if(g){geoC.delete(id);geoC.set(id,g)}else{g=getBin('m/'+id+'.txt').then(parse);g.catch(()=>geoC.delete(id));geoC.set(id,g);if(geoC.size>7){const k=[...geoC.keys()].find(k=>k!=='ti'&&k!==id);geoC.delete(k);unpack(k)}}return g};
const gjithe=new Set(); // krejt figurat e krijuara, që asnjë të mos mbetet në memorie
async function make(id,o={},r=run){const g=await geo(id);if(r!==run)throw new Stop;const p=new Actor(g,id,o);p.id=id;for(const x of gjithe)if(x.gone)gjithe.delete(x);gjithe.add(p);p.root.userData.act=1;p.root.visible=false;p.root.position.set(0,0,-30);W.s.add(p.root);p.setEnv(null,1);try{await Promise.race([p.ready(),new Promise(k=>setTimeout(k,12000))])}catch(x){p.dispose();throw x}if(r!==run){p.dispose();throw new Stop}
  for(const t of new Set(p.tx)){if(p.gone)throw new Stop;/* loja u ndërpre gjatë ngarkimit: mos ngarko tekstura të fshira */try{W.r.initTexture(t)}catch{}await new Promise(k=>setTimeout(k,window.__fast?0:12))}p.root.visible=true;await gati3d(r);if(r!==run){p.dispose();throw new Stop}p.root.visible=false;return p}
const GAZ={smile:1.1,squint:.32,browUp:.28,upUp:.12},FEAR={browUp:.55,frown:.28,wide:.18,stretch:.12},CALM={browUp:.2,frown:.12},RAGE={jaw:.85,browDown:.9,sneer:.8,upUp:.7,lowDown:.7,stretch:.35,wide:.4},DEADF={jaw:.32,upUp:.3,lowDown:.35,sneer:.35,browDown:.5};
// ata që kanë pamje të vetën mbi një trup të përbashkët
const PAMJA={zekri:{tint:'#e6c4ac',cloth:'#4a5a3c'},strategi:{cloth:'#747474'},hamiti:{tint:'#dcbf9f',cloth:'#7d6a4e'},xhaviti:{tint:'#e2c6ae',cloth:'#8d9bb0'},esati:{tint:'#dcb89a',cloth:'#5a4a44'},dreni:{cloth:'#747474'}};
const VESHJA={zekri,strategi:p=>{p.larg=.08},hamiti:p=>{for(const k of['helmet','tools'])if(p.mesh[k])p.mesh[k].visible=false;kapela(p,{strehe:1,ngjyra:'#4a4234'})},xhaviti:p=>kapela(p,{ngjyra:'#2c3a31'}),dreni:p=>{p.larg=.05}};
function human(e,r,v){const f=H[e.id][1],k=e.k=='M';let o={f,v,...(PAMJA[e.id]||{})};if(k){const w=G.i<8?.95:G.i<15?.72:.56,v=[.22,.1,0,.1];for(const s of e.sg)SIGN[s][0].forEach((x,i)=>v[i]=Math.max(v[i],x*w));o={f,inf:v,bp:v[2]>.3?(f?[-.065,1.445,.045,.085]:[-.075,1.515,.05,.09]):[0,0,0,0],blinks:0,twitch:G.i<8?1:.5,breath:0}}else Object.assign(o,mkOps(e));return make(MD(e.id),o,r).then(p=>{p.e=e;mkVendos(p,e);if(PAMJA[e.id])p.id=e.id;const own=VESHJA[e.id];if(own){own(p);p.setEnv(null,1)}p.inft=k;p.face=k?{...CALM,...(G.i<8?{jaw:.06}:{})}:{...FEAR};if(!k&&(e.id=='vrapuesja'||e.id=='shefi'))p.pant=1;if(e.k=='F'&&G.inf?.[e.id])BR.pamja(p,G.inf[e.id].st);if(k&&G.i<15)p.tilt=rnd(.08,.2)*(Math.random()<.5?1:-1);return p})}
function beast(e,r){return make(MD(e.id),{...(e.id=='z5'?{tint:'#8f9a94',cloth:'#4b443b'}:e.id=='z7'?{tint:'#b9c2ae'}:e.id=='z6'?{kembe:1,inf:[0,0,1,0],bp:[.105,.46,.03,.36]}:{}),z:1,cut:1,blinks:0,twitch:.8,f:Z[e.id].f},r).then(p=>{p.e=e;p.dead=1;p.face={...DEADF};p.jr=.25;if(Z[e.id].low)p.pm=1.5;if(e.id=='z5'){p.id='z5';lugati(p);p.setEnv(null,1);p.twitch=.35;p.lookW=1}if(e.id=='z7'){jehona(p);p.setEnv(null,1);p.twitch=.5;p.tilt=.22;p.face={jaw:.5,lowDown:.4,stretch:.3,browUp:.5}}return p})}
// si compileAsync, por nuk ngec kur dikush largohet nga skena gjatë përgatitjes
async function gati3d(r){try{const M=W.r.compile(W.s,W.c),t=performance.now();while(M.size&&r===run&&performance.now()-t<8000){for(const m of M){const q=W.r.properties.get(m).currentProgram;if(!q||q.isReady())M.delete(m)}if(M.size)await new Promise(k=>setTimeout(k,10))}}catch{}}
const make1=async(e,r)=>{if(e.k=='D'){KR.sende(e);const z=Z[e.z]?e.z:'z1',p=await beast({k:'B',id:z},r);p.shoku=await beast({k:'B',id:DYTI[z]},r);return p}
  const p=await(e.k=='B'?beast(e,r):human(e.id=='xhaviti'?{k:'H',id:'hamiti'}:e,r));
  if(e.id=='cima')p.shoku=await human({k:'H',id:'dreni'},r);if(e.s2==2)p.thmi=await merrFemijet(r);
  if(e.id=='xhaviti'){p.shoku=await human({k:'H',id:'xhaviti'},r)}else if(e.id=='esati')p.zombi=await beast({k:'B',id:'z6'},r);return p};
const face=a=>Math.atan2(Math.sin(a),Math.cos(a));
async function walk(p,x,z,clip='walk',rate=1,fc,run_){ // ec me shpejtësinë e vërtetë të lëvizjes; niset e ndalet gradualisht, jo në një çast
  const P=p.root.position,id=p.mv=(p.mv||0)+1,c=p.play(clip,.28,rate),v=run_||Math.max(.2,c.v*rate*(p.leg*100/c.leg));p.sd=0;let u=p.t-(p.tv??-9)<.12?Math.min(v,p.u||0):0,ec=0;
  await until(dt=>{if(id!==p.mv||p.halt)return 1;const dx=x-P.x,dz=z-P.z,d=Math.hypot(dx,dz);if(d<.05){if(fc==null&&ec){P.x+=p.vx*dt;P.z+=p.vz*dt}return 1}
    u=Math.min(v,fc==null?v:.2+Math.sqrt(6.4*Math.max(0,d-.04)),u+dt*Math.max(4.5,v*3));const s=Math.min(d,u*dt);ec=1;p.u=u;p.tv=p.t;p.rate=p.rr=rate*Math.max(.4,u/v);p.vx=dx/d*u;p.vz=dz/d*u;P.x+=dx/d*s;P.z+=dz/d*s;p.root.rotation.y+=face(Math.atan2(dx,dz)-p.root.rotation.y)*Math.min(1,dt*7);p.sd+=s;const L=Math.max(.3,Math.min(.8,v*.42));if(p.sd>L){p.sd=0;p.qete||step(p,v)}});
  if(id===p.mv&&fc!=null)await turn(p,fc)}
// kthimi në vend: pak, trupi rrotullohet vetë; më shumë, kthehet me hapa
async function turn(p,a){const id=p.mv,q=face(a-p.root.rotation.y),n=Math.abs(q);if(n>.3&&p.sx!='z'&&!p.inft){const E=hapi(p),P=p.root.position;p.play('idle',.3);E.shko(P.x,P.z,a,{T:.5+.3*n,n:n>1?4:2});return until(()=>E.mbaroi||p.gone)}
  return until(dt=>{if(id!==p.mv)return 1;const q=face(a-p.root.rotation.y);p.root.rotation.y+=q*Math.min(1,dt*6);return Math.abs(q)<.05||p.gone})}
// hapat e vegjël (hapat.js); te vendi i vet arrin duke u kthyer kah lojtari, jo duke u rrotulluar në vend
const hapi=p=>p.ec??=hapat(p,q=>q.qete||step(q,.2));
async function zeVendin(p,s,f=.75,x=s*.60,z=.62){const E=hapi(p);p.play('idle',.4);E.shko(x,z,-s*f,{T:1.2,n:4,vx:p.vx,vz:p.vz});await until(()=>E.mbaroi||p.gone)}
function step(p,v){const z=p.root.position.z,k=z<-.1,g=cl(.16+v*.1,.1,.55)/(1+Math.abs(z-W.pos.z)*.22);S.var(z>-.1?'sm':W.k=='zyra'?'sc':'st',z>-.1?4:W.k=='zyra'?4:6,{g,k,r:rnd(.9,1.1),p:cl(p.root.position.x*.5,-.6,.6)})}
// zëri i zombit: secili e ka trashësinë e vet, forca sipas largësisë, ana sipas vendit
const zo=(p,c,o={})=>{const id=p?.e?.id,q=Z[id],P=p?.root.position,v=p?p.zeri??=(q?.big?.88:(q?q.f:H[id]?.[1])?1.12:1)*rnd(.95,1.05):1;return S.zo(Array.isArray(c)?pick(c):c,{k:!P||P.z<-.1?1:0,p:P?cl(P.x*.6,-.6,.6):rnd(-.4,.4),...o,g:(o.g??1)*(P?cl(1.12-Math.abs(P.z-Math.min(0,W.pos.z))*.055,.55,1.1):1),r:(o.r||1)*v*rnd(.94,1.06)})};
async function doors(to,s=.9){const r=run;S.play(to?'close':'open',{g:.75});const a=W.door;let t=0;await until(dt=>{t+=dt/s;const k=cl(t,0,1);W.door=a+(to-a)*k*k*(3-2*k);return t>=1},r);if(to&&TR?.on)sleep(.45).then(()=>TR.kthe()).catch(()=>{})}
// flet një rresht: zë, buzë, titra
async function talk(p,key,o={}){const id=p?p.id:'ti',r=run,k=p?p.root.position.z<-.12:false;if(p)p.root.updateMatrixWorld();const l=await pas(S.say(id,key,{k,g:o.g??(p?1.05:.95),z:p&&p.inft}),r);if(!l)return;sub(o.who??(p?(p.known?H[id][0]:'?'):'Ti'),l.t,Math.max(1.6,l.d+.7));if(p){p.say(l);if(o.clip)p.play(o.clip,.35)}await sleep(l.d+(o.gap??.15),r)}
const line=(k,z)=>z?'z'+k:k;
// ---------- pastrimi, radha
function clearAll(){S.cut();cur?.dispose();cur=null;shok=[];ins=[];FL=[];dalin.clear();W.zj=null;for(const p of gjithe)if(p!==me)p.dispose();gjithe.clear();if(me)gjithe.add(me);act={};near=0;btn([]);D?.ndal();TR?.pastro();KR?.hiq();FN?.pastro();$('krt').hidden=true;W.insp=0;$('zgj').hidden=true;$('zgj').replaceChildren();W.ndalu();$('push').hidden=true;$('tip').classList.remove('on');$('sub').classList.remove('on');W.resetDoor();W.dalja(0);W.dy=pamF=null;W.torch.angle=.40;W.torch.color.set('#ffe9cf');W.calm=0;Object.assign(W,{powerT:1,redT:0,pitch:0,zoom:0,torchOn:1,ride:0,yaw:0,yawK:0,hurt:0,flick:0,hallT:1,tx:0,ty:0,tI:30,dawnT:0,mir:0,ex:1.3});W.pos.set(0,1.63,KZ);W.pl[2].position.set(0,2.22,.95)}
// kush mbetet jashtë mund të kthehet: ose ende njeri (rasti i dytë), ose i kafshuar
function kthehet(e){if(G.test||e.again||VEQ.includes(e.id)||rasti()>.7)return;const L=G.deck.map((x,k)=>k).filter(k=>k>G.i+1&&G.deck[k].k=='M'&&!G.deck[k].again);if(!L.length)return;const j=L[0],m=rasti()<.5;G.deck=[...G.deck];const{dr,kl}=G.deck[j];G.deck[j]={...(m?{k:'M',id:e.id,again:1,sg:['kafsh',pick(['vena','sy','lekura'])],gj:0}:{k:'H',id:e.id,again:1}),...(dr?{dr}:{}),...(kl?{kl}:{})}}
const humb=(p,e,t)=>{G.q=0;for(const id of e.id=='xhaviti'?['hamiti','xhaviti']:e.id=='cima'?['cima','dreni']:[e.id])if(!G.jashte.some(x=>x.id==id))G.jashte.push({id,i:G.i});if(!e.again){G.lost++;kthehet(e)}tip(t)};
const themeAt=i=>THEMES[(i/2|0)%4];
// shenjat që fitohen
const arrit=k=>FN.arrit(k);
// ---------- nisja
async function start(at,test,dt){
  const r=++run,c=at&&G.cp?G.cp:null;$('fade').classList.add('on');await new Promise(k=>setTimeout(k,300));if(r!==run)return;clearAll();
  if(test){const d=radha(),x=d.find(e=>e.id=='strategi');x.s2={s2:1,s4:2}[test]||0;const id=/s2|s4/.test(test)?'strategi':test;let i=test=='s3'?12:d.findIndex(e=>e.id==id);if(test=='plot')d[i=9]={k:'H',id:'gruaja'};if(BRT[test])i=BRT[test](d);if(i<0)d[i=3]={k:Z[id]?'B':'H',id};G={...G0(),i,deck:d,test};if(BRT[test])BRT[test](d,1);if(test=='plot')G.saved=perziej(['biznesi','plaku','linda','arberi','teuta','studenti','shefi','vrapuesja']).slice(0,vend()-2).concat('vajza','roja')}else if(c){const q=JSON.parse(JSON.stringify(c));G={...G0(VE[q.ve]?q.ve:'normal'),...q,fit:[],cara:0,hp:Math.max(60,+q.hp||100),cp:c};G.vp=0;G.vp=Math.max(0,G.saved.length-vend());G.deck=radha(q.deck,q.i,Math.random,ve().gj,undefined,[...G.saved,...G.nxj,...[...G.shk,...G.jashte].map(x=>x.id)])}else if(dt){G=G0('normal');G.dita=dt;G.deck=radha([],0,fara('lugati'+dt),ve().gj)}else{G=G0();G.deck=radha([],0,Math.random,ve().gj)}
  /* kush nuk e ka pa ende Strategin me fëmijët e takon në këtë lojë */if(!test&&!dt&&!kuj(ls(),'lugatiFe')){const x=G.deck.find((e,i)=>i>=G.i&&e.id=='strategi'&&e.k=='H');if(x)x.s2=2}
  for(let k=100;k>G.hp+8;k-=14)W.dent(.6);W.door=1;W.leaves(0);G.floor=N0-G.i;W.show(G.floor,'v');$('menu').hidden=$('end').hidden=true;$('hud').hidden=false;hud();G.on=true;gjalle(1);zgjuar(1);kuj(ss(),'lugatiGl',null);S.loop('lift',.55);S.loop('room',.16);S.loop('buzz',.05);S.loop('dawn',0);S.loop('dread',0);
  try{await prov(()=>S.merr(),r);chk(r);merrFytyrat();if(test){$('fade').classList.remove('on');liroMe();if(test=='plot'){await ktheju({ins:G.saved.slice(-2).map(id=>[id,1])},r);hud()}if(BRT[test]&&G.saved.length){await ktheju({ins:G.saved.slice(-2).map(id=>[id,1])},r);hud()}if(test=='s3')await strategiNeLift(r);else await stop(r);if(ins.some(p=>p.id=='zekri'))await zekriFlet(r);await sleep(1.2);S.hush();++run;G.on=false;menu();return}if(!c)await intro();else{await ktheju(c,r);$('fade').classList.remove('on')}liroMe();for(;G.i<N0;G.i++){if(G.i%4==0&&!ve().pa&&!G.dita){G.cp=JSON.parse(JSON.stringify({...G,ins:ins.map(p=>[p.e.id,p.told?1:0]),cp:null}));if(G.i)putCP(G.cp)}G.q=1;const py=G.pye;await stop(r);G.h+=G.q?1:0;G.pq=G.pye==py?(G.pq||0)+1:0;if(G.pq>7)arrit('pyetje');if(G.deck[G.i].dr&&TR.ndez<4)arrit('terr')}await finish()}catch(e){if(!(e instanceof Stop)){console.error(e);S.hush();$('fade').classList.remove('on');btn([]);sub('','Diçka nuk u ngarkua. Kontrollo internetin.',6);setTimeout(()=>r===run&&menu(),2500)}}
}
// provat e reja: dikush që e fsheh kafshimin (te dera), dikush që ndryshon në lift
const BRT={fsheh:(d,g)=>{if(!g){d[5]={k:'F',id:pick(['mjeku','vajza','roja','teuta']),vk:null,an:Math.random()<.5?1:0};d[5].vk=pick(FSHEH[d[5].id]);return 5}},
  kolla:(d,g)=>{if(!g){const id=pick(['genci','teuta','biznesi','gruaja']);d.splice(4,1,{k:'F',id,vk:pick(FSHEH[id]),an:Math.random()<.5?1:0});d[6]={k:'H',id:'blerimi'};return 6}const f=d[4].id;G.saved=['roja',f];G.kuti=1;G.inf={[f]:{i0:4,st:1,di:0}}},
  dalja:(d,g)=>{if(!g){d[10]={k:'D',id:'dalja',z:pick(['z1','z3','z4']),s:perziej(['bat','kuti','vegla'])};return 10}G.saved=['roja',pick(['plaku','teuta'])];G.hp=58;G.bat=35},
 terr:(d,g)=>{if(!g){const x=Math.random();d[8]=x<.45?{k:'B',id:pick(['z1','z2','z3','z4']),dr:1}:x<.85?{k:'H',id:pick(['blerimi','linda','arberi','valbona']),dr:1}:{k:'M',id:pick(['blerimi','linda']),sg:['sy','vena'],gj:0,dr:1};return 8}G.saved=['roja','genci']},
  zeri:(d,g)=>{if(!g){d[9]={k:'J',id:'z7',t:Math.random()<.4?1:2};return 9}G.saved=['roja',pick(['plaku','teuta'])];G.jashte=perziej(['arberi','linda','mjeku','vajza','shefi','blerimi']).slice(0,2).map((id,k)=>({id,i:2+k*3}))},
  zombi:(d,g)=>{if(!g){const id=pick(['genci','vajza','biznesi','gruaja']);d.splice(4,1,{k:'F',id,vk:pick(FSHEH[id]),an:0});d[8]={k:'H',id:'blerimi'};return 8}const f=d[4].id;G.saved=['roja',f];G.inf={[f]:{i0:4,st:3,di:0}}}};
// ata që ishin në lift kur u ruajt kati janë prapë brenda
async function ktheju(c,r){const L=(c.ins||c.saved.slice(-2).map(id=>[id,1])).slice(-2);let n=0;for(const[id,told]of L){const s=n++?-1:1;try{const p=await human(hyrja(id),r);p.setEnv(W.env0,.9);p.root.position.set(s*.6,0,.62);p.root.rotation.y=-s*.75;p.root.visible=true;p.look=V(0,1.6,1.3);p.face={...CALM};p.known=1;p.told=told;p.play('idle',0);ins.push(p)}catch(x){chk(r)}}}
// trupi i lojtarit dhe pasqyra duhen vetëm në fillim dhe në fund; ndërkohë lirohen nga memoria
const liroMe=()=>{if(!me)return;gjithe.delete(me);me.dispose();me=null;W.mirror.getRenderTarget().dispose()};
async function intro(){ // sheh veten në pasqyrë
  if(!me)me=await make('ti');me.root.traverse(o=>o.layers.set(1));me.root.visible=true;me.setEnv(W.env0,1);me.root.position.set(0,0,1.02);me.root.rotation.y=0;me.look=V(0,1.64,2.9);me.face={frown:.08};me.play('idle',0);W.pos.set(0,1.63,1.0);W.yaw=W.yawS=Math.PI;W.torchOn=0;W.ride=1;W.mir=1;W.pl[2].position.set(0,2.05,1.55);
  $('fade').classList.remove('on');await sleep(.9);const l=await pas(S.say('ti','intro',{g:1}));if(l){me.say(l);sub('Ti',l.t,l.d+.8);await sleep(l.d+.5)}me.fc.smile=0;S.play('click');W.torchOn=1;W.tI=6;await sleep(.35);W.yawK=2.1;W.yaw=0;{const z0=W.pos.z;let t=0;await until(dt=>{t+=dt;const k=cl((t-.25)/1.2,0,1);W.pos.z=z0+(KZ-z0)*k*k*(3-2*k);return t>=1.7})}W.tI=30;W.mir=0;W.yawK=0;me.root.visible=false;W.pl[2].position.set(0,2.22,.95)}
// klipi i Zekrit me dy zëra; lifti zbret një kat dhe dera s'hapet derisa të kryhet: i pari është lojtari, i dyti Zekri; goja i lëviz vetëm kur flet ai
async function zekriRide(q){const r=run,l=await pas(S.say(q.id,'ride',{g:1.35}),r);if(!l)return;q.say(l);let t=0,n=-1;await until(dt=>{t=l.now?l.now():t+dt;const i=l.s.findLastIndex(s=>t>=s[0]-.03);if(i>n){n=i;const s=l.s[i];sub(s[2]?'Zekri':'Ti',s[3],s[1]-s[0]+.5);q.play(s[2]&&s[1]-s[0]>.5?'talk2':'idle',.3)}return t>=l.d+.15})}
async function zekriFlet(r){const q=ins.findLast(p=>p.id=='zekri');q.told=1;W.ride=1;S.loop('lift',.22);S.loop('room',.05);S.muffle(1);await sleep(.1);W.yaw=q.root.position.x>0?-.48:.48;W.tI=6;await sleep(.4);q.look=null;await zekriRide(q);S.loop('lift',.6);S.loop('room',.16);q.play('idle',.5);W.yaw=0;await sleep(.5)}
// Strategi: vjen ngadalë duke folur në telefon; lojtari vetëm e lë brenda ose e mbyll derën
// del vetëm një herë te dera, me njërin nga dy zërat (e.s2: i dyti); nëse ka hyrë me të parin, më vonë lifti ngec dhe i bie telefoni
async function strategiVjen(p,e){
  const r=run,P=p.root.position,z0=-8.6,z1=-.9,afar=V(.75,1.2,2.4);P.set(.1,0,z0);p.root.rotation.y=0;p.root.visible=true;p.known=1;p.look=afar;p.lookW=1;p.face={...CALM,browDown:.3};p.play('idle',0);p.tel=telefoni(p,1);p.tel(1,1);p.root.updateMatrixWorld();await pas(S.gatit('strategi'),r);await doors(0);S.loop('room',.05);
  let c=null;act.let=lejo(1,()=>c='let');act.shut=()=>c='shut';act.ask=null;$('let').disabled=false;btn(['let','shut']);
  const l=await S.say('strategi',e.s2?'biseda2':'biseda',{k:1,g:1.5}),src=S.vs,off=()=>{try{src?.stop()}catch{}};if(r!==run||!l){off();chk(r);return}
  p.say(l);let t=0,n=-1,fund=0;
  // biseda në telefon vazhdon vetë, edhe kur ai hyn në lift
  const zeri=until(dt=>{if(fund)return 1;t=l.now?l.now():t+dt;const i=l.s.findLastIndex(s=>t>=s[0]-.03);if(i>n){n=i;const s=l.s[i];sub(s[2]?'Strategi':'Në telefon',s[3],Math.min(6,s[1]-s[0]+.4))}return t>=l.d}).then(()=>{fund=1;if(c!='shut')p.tel(0)});zeri.catch(off);
  const wc=p.clip('walk'),wv=wc.v*p.leg*100/wc.leg,v=1.08;let go=null,sd=0,w=0; // hap normal; bisedën e vazhdon te dera
  await until(dt=>{const q=v,m=P.z<z1;if(go!==(m?q:0)){go=m?q:0;p.play(m?'walk':'talk2',.4,m?q/wv:1)}if(m){P.z=Math.min(z1,P.z+q*dt);P.x*=1-dt*.15;sd+=q*dt;if(sd>wv*wc.dur/2){sd=0;step(p,q)}}else if(!near){near=1;W.zoom=1;W.tI=22}
    if(fund&&!m&&p.look){p.look=null;p.play('nerv',.5)}if(fund&&!m)w+=dt;return c=='shut'||c=='let'&&!m||w>25});
  near=0;btn([]);W.zoom=0;S.loop('room',.16);
  if(c=='let'){await zbresin(r,p);await hyn(p,e);p.told=1;if(!e.s2)G.ng=Math.min(N0-1,G.i+2+(Math.random()*4|0));S.brenda('strategi');if(!fund)p.look=V(0,1.45,-1.2);await doors(1);S.muffle(1);if(!fund){W.tI=15;S.loop('lift',.22);await zeri;p.look=V(0,1.6,1.3)}S.loop('lift',.6);return}
  fund=1;off();p.sp=null;p.halt=true;p.look=null;p.play('idle',.4);p.face={browUp:1,frown:.6};await doors(1,1);S.muffle(1);humb(p,e,'Strategi ishte njeri. E humbe.');await sleep(.4);S.var('hu',5,{k:1});zo(null,'rz',{g:.75});zo(null,'mz',{g:.7,d:.5});p.root.visible=false;await sleep(1.5)
}
// Strategi me dy fëmijët e vet (e.s2: 2). Është në live: telefonin e mban para fytyrës, vajzën për dore. Djali e pyet a është mirë, ai i përgjigjet me të mirë,
// pastaj nervozohet me dikë në telefon dhe fëmijët i mbulojnë veshët. Fëmijët janë gjithmonë mirë: nuk zënë vend në lift, nuk e mbajnë derën,
// dalin nga pamja para katit tjetër dhe, po u mbyll dera, zbresin me të nga shkallët
const meFemije=()=>hyrja('strategi').s2==2,emriF=id=>id=='strategi'&&meFemije()?'Strategi me dy fëmijët':emri(id);
async function merrFemijet(r,v){const L=[];for(const id of['femija1','femija2']){const k=await make(id,{f:0,v},r);k.e={k:'H',id};k.known=1;k.fe=1;k.face={...FF.q};L.push(k)}return L}
let FL=[];const femijetPrapa=()=>{for(const k of FL.splice(0))k.gone||prapa(k)};
// në lift, sa flet ai, pamja kthehet herë te ai (0), herë te fëmijët (1): [sekonda, kush]
// pas fjalës së fundit ai e mbyll live-in (deri në sekondën ULET), pastaj e ul telefonin dhe pamja shkon te fëmijët deri në MBYLLET
const PAMJE=[[17.8,1],[20.6,0],[24.3,1],[27.2,0],[32.75,1]],ULET=32.35,MBYLLET=34.7;
async function femijetVjen(p,e){
  const r=run,[a,b]=p.thmi,P=p.root.position,N3=[p,a,b],sp=W.k=='spital',zN=-4.6,v=1.1,EC=['walk','fast','fast'],sy=['r','r'],tg=[V(0,0,0),V(0,0,0),V(0,0,0)],dr=[1,-1];let c=null,fund=0,mb=0,kth=0,brenda=0,pj=-1,kb=0,tani=0,pk=0;
  /* në spital majtas është karroca, në zyrë dollapët, në bodrum kutitë: rruga lakohet pak */const X=sp?[.31,-.26,.87]:W.k=='bodrum'?[-.03,-.58,.50]:[0,-.57,.56],XN=sp?[.33,-.31,.89]:W.k=='zyra'?[.11,-.55,.73]:[0,-.71,.62],XD=[0,-.68,.65],ZD=[-1.22,-.98,-.97],sh=N3.map((w,i)=>{const c=w.clip(EC[i]);return c.v*w.leg*100/c.leg});
  N3.forEach((w,i)=>{w.root.position.set(X[i],0,[-10.7,-10.54,-10.63][i]);w.root.visible=true;w.root.rotation.y=0;w.known=1;w.qete=1;w.play(EC[i],0,v/sh[i],i*.37)});shok=[a,b];
  const tl=p.tel=telefoni(p,1);tl.live=1;tl(1,1);p.gju=.45;p.pm=.26;/* e ul kokën vetëm pak, që t'i shihet fytyra */const ul=innerWidth>innerHeight?-.13:0;/* në ekran të shtrirë pamja ulet pak, që teksti të mos i mbulojë fëmijët */const D=tregimi(p,a,LIVE),Q=[trupi(a),trupi(b)],VS=[veshet(a),veshet(b)],dd=perDore(p,b);dd.mbaj();for(const w of N3)w.root.updateMatrixWorld();
  const shiko=dt=>{if(r!==run||N3.some(w=>w.gone)){movers.delete(shiko);return}[a,b].forEach((k,i)=>{const m=sy[i],T_=tg[i];if(m=='l'){k.look=null;return}if(m=='r')T_.set(k.root.position.x*.8,1.1,k.root.position.z+4);else{(m=='b'?p:i?a:b).b.Head.getWorldPosition(T_);T_.y+=m=='b'?.04:.07}k.look=T_});
    /* ai shikon te telefoni; djalin sa i përgjigjet dhe kur e mbaron live-in */const dj=fund?!mb:tani>2.5&&tani<6.05;tl.syte=dj||fund?0:1;if(dj){a.b.Head.getWorldPosition(tg[2]);tg[2].y+=.06}p.look=dj?tg[2]:brenda?V(0,1.6,1.3):null;
    if(brenda==2&&!mb){const k=PAMJE.findLast(x=>tani>=x[0])?.[1]||0;if(k!=pk)kthe(pk=k)}};movers.add(shiko);
  await pas(S.gatit('femijet'),r);S.loop('room',0);S.loop('buzz',0);S.loop('boil',0);await doors(0);
  act.let=lejo(1,()=>c='let');act.shut=()=>{c='shut';for(const w of N3){w.halt=true;w.mv=(w.mv||0)+1}/* dera mbyllet menjëherë, edhe kur janë ende larg */};act.ask=null;$('let').disabled=false;btn(['let','shut']);
  const ik=()=>c=='shut',pr=f=>until(dt=>ik()||f(dt)),kthe=k=>{const q=1-.8*cl((innerWidth/innerHeight-.46)/1.1,0,1);const g=(1-q)/.8;W.yaw=(k?.37:-.48)*q;W.pitch=-.17*g-(k?.13*(1-g):0);/* në ekran të gjerë shihen krejt; atëherë drita kthehet te ai që shikohet */W.tx=(k?-.30:.41)*g;W.ty=(k?-.10:.14)*g;W.yawK=3;W.tI=(k?9:6)+4*g};
  const bej=([,i,s,f,m,t_])=>{const k=i?b:a;if(s)sy[i]=s;if(f)k.face=FF[f];if(m===1)VS[i].mbulo();if(m===0)VS[i].lesho();if(t_)Q[i].vendos([t_[0]*dr[i],...t_.slice(1)])};
  const fol=async()=>{const l=await pas(S.say('femijet','live',{k:1,g:1.45}),r);if(!l||ik())return;if(!G.test)kuj(ls(),'lugatiFe',1);p.say(ndaj(l,0));a.say(ndaj(l,1));D.nis();for(const q of Q)q.nis();let t=0;await pr(dt=>{tani=t=l.now?l.now():t+dt;const i=l.s.findLastIndex(s=>t>=s[0]-.03);if(i>pj){pj=i;const s=l.s[i];if(s[3])sub(s[2]?'Djali':'Strategi',s[3],s[1]-s[0]+.45)}while(kb<FEM.length&&t>=FEM[kb][0])bej(FEM[kb++]);if(t>6)dd.lesho(.35);D.fol(t,dt,l.a);if(D.fytyra)p.face=D.fytyra;return t>=ULET})};
  const ec=(w,x,z,q)=>{const i=N3.indexOf(w),t=walk(w,x,z,EC[i],v/sh[i],q),m=w.mv;return t.then(()=>w.halt||q==null||w.mv!==m||w.play('idle',.4))};
  const kthehu=()=>{if(!kth++)for(const[w,q]of[[p,-.75],[a,.75],[b,.6]])if(Math.abs(face(w.root.rotation.y-q))>.2)turn(w,q).catch(()=>{})};
  // zëri mbaroi: ai e ul telefonin dhe kthehet kah fëmijët me të mirë; ata i lëshojnë veshët dhe shikohen
  const mbyllja=fol().then(()=>{fund=1;D.ul();dd.lesho();while(kb<FEM.length&&FEM[kb][0]<ULET)kb++;tani=ULET;if(c!='shut'){tl(0);p.face={...CALM,smile:.4};if(brenda==2){kthehu();S.loop('lift',.6)}}return pr(dt=>{tani+=dt;while(kb<FEM.length&&tani>=FEM[kb][0])bej(FEM[kb++]);return tani>=MBYLLET})}).then(()=>{mb=1;if(c=='shut')return;VS.forEach(x=>x.lesho());sy[0]=sy[1]='l';for(const k of[a,b])k.face=FF.q;for(const q of Q)q.vendos([]);p.face={...CALM,smile:.25}});mbyllja.catch(()=>{});
  // në gjysmë të rrugës ndalet sa e merr zjarrmia; po u shtyp "Lëre brenda", vazhdon drejt
  let nd=0;Promise.all([ec(p,XN[0],zN,0),ec(a,XN[1],zN+.24,.35),ec(b,XN[2],zN+.10,-.35)]).then(()=>nd=1).catch(()=>{});await pr(()=>nd||c=='let');
  if(!ik()&&c!='let'){W.zoom=.7;W.pitch=ul*.5;await pr(()=>c=='let'||fund||tani>10.8)}W.zoom=0;
  if(!ik()){dd.lesho(.35);W.pitch=ul;const te=async(w,i,q)=>{if(sp)await ec(w,X[i],-1.95);if(!ik())await ec(w,XD[i],ZD[i],q)};await Promise.all([te(p,0,0),sleep(.12).then(()=>ik()||te(a,1,.32)),sleep(.2).then(()=>ik()||te(b,2,-.32))])}
  if(!ik()){near=1;W.zoom=innerWidth<innerHeight*.7?.06:.22;/* në ekran të ngushtë duhet të zënë vend që të tre */W.pitch=ul;W.tI=22;let w=0;await pr(dt=>{if(fund)w+=dt;return c=='let'||w>25})}
  near=0;btn([]);W.zoom=W.pitch=0;const buze=()=>{S.loop('room',.16);S.loop('buzz',.05)};
  if(c=='let'){
    if(G.zb){/* i lëshojnë rrugë atij që del */const s=SHT[W.k][0],[u,w]=s<0?[b,a]:[a,b];for(const[k,x,z]of[[u,-s*1.0,-2.12],[w,-s*.34,-2.42]])walk(k,x,z,'fast',1.1,-s*-.3).then(()=>k.play('idle',.4)).catch(()=>{});await zbresin(r,p)}
    ins.forEach(prapa);ins=[];brenda=1;S.brenda('femijet');dr[1]=1;D.ngusht(.3);/* te dera krahun e mban afër trupit */for(const w of N3){w.halt=false;w.setEnv(W.env0,.9)}
    const hy=(w,x,z,f,x0)=>walk(w,x0,.05,EC[N3.indexOf(w)],w==p?1:1.1).then(()=>{if(w==p&&!fund)kthe(0);return zeVendin(w,1,f,x,z)}).then(()=>{if(w==p)D.ngusht(1)});
    /* fëmijët hyjnë të parët */await Promise.all([hy(a,-.55,.86,fund?-.75:-1,-.24),sleep(.35).then(()=>hy(b,-.27,.36,fund?-.6:-.75,-.10)),sleep(1.15).then(()=>hy(p,.60,.62,fund?.75:1.15,.22))]);
    cur=null;shok=[];ins.push(p);FL=[a,b];brenda=2;for(const k of FL){dalin.add(k);k.qete=0}p.told=1;p.qete=0;G.saved.push('strategi');G.jashte=G.jashte.filter(x=>x.id!='strategi');G.hp=Math.min(100,G.hp+2);hud();await doors(1);S.muffle(1);
    if(!fund)S.loop('lift',.16);await mbyllja;
    movers.delete(shiko);D.fund();p.pm=p.gju=0;for(const q of Q)q.ul();kthehu();p.look=V(0,1.6,1.3);a.look=b.look=null;W.yaw=W.pitch=W.tx=W.ty=0;/* kthimi te dera i qetë */W.yawK=2.8;sleep(1.5).then(()=>{if(W.yawK==2.8)W.yawK=0}).catch(()=>{});W.tI=15;S.loop('lift',.6);buze();tip('Strategi hyri me dy fëmijët. Fëmijët nuk zënë vend.',4);return}
  S.cut('femijet');$('sub').classList.remove('on');D.fund();for(const q of Q)q.ul();VS.forEach(x=>x.lesho(.4));movers.delete(shiko);dd.lesho();tl.syte=0;for(const w of N3){w.look=null;w.sp=null;w.halt=true;w.play('idle',.3)}p.face={browUp:.9,frown:.4};a.face=b.face=FF.t;await doors(1,1);S.muffle(1);buze();
  // askush nuk humb: babai i merr fëmijët dhe zbresin nga shkallët
  G.q=0;G.lost++;G.shk.push({id:'strategi',i:G.i,ok:1});tip('Strategi i mori fëmijët dhe po zbresin nga shkallët.',4);for(let i=0;i<7;i++){await sleep(i?.27:.5);S.var('st',6,{k:1,g:.34-.04*i,p:-.25,r:rnd(.95,1.15)})}for(const w of N3)w.root.visible=false;await sleep(.8)
}
// lifti ngec mes kateve, Strategit i bie telefoni në xhep, e nxjerr, lajmërohet dhe flet derisa të niset prapë
async function strategiNeLift(r){
  let q=ins.find(p=>p.id=='strategi');if(!q){q=await prov(()=>human({k:'H',id:'strategi'},r),r);chk(r);q.setEnv(W.env0,.9);const o=ins.length>1?ins.shift():null;o&&prapa(o);const s=ins[0]&&ins[0].root.position.x>0?-1:1;q.root.position.set(s*.6,0,.62);q.root.rotation.y=-s*.75;q.root.visible=true;q.face={...CALM};q.known=q.told=1;q.play('idle',0);ins.push(q)}
  await pas(S.gatit('strategi'),r);await sleep(1);W.ride=0;S.loop('lift',0,.3);S.play('boom',{g:.6});S.play('crk1',{g:.5});W.shake=1;W.flick=.5;buzz(80);tip('Lifti ngeci mes kateve.');await sleep(1.1);W.flick=.06;S.loop('room',.05);
  // flet në telefon; lojtari e kthen kokën, e sheh një herë dhe kthehet kah dera
  const sx=q.root.position.x>0?1:-1,tel=q.tel??=telefoni(q,sx>0?1:0),larg=V(sx*.1,1.45,-1.2);q.look=larg;q.face={...CALM,browDown:.3};
  const zil=S.ring();try{await sleep(1.7);tel.bie=1;tel(1);await until(()=>{if(tel.k<2.35)zil.hap();return tel.k<1.1});await sleep(1)}finally{zil.ndal();tel.bie=0}S.play('click',{g:.25});await until(()=>tel.k<.2);
  const zg=rnd(3,8),shiko=t=>{const a=t>.35&&t<.35+zg;W.yaw=a?-sx*.48:0;W.yawK=a?3.2:2.6;W.tI=a?6:15;q.look=t>.35+zg*.45&&t<.35+zg*.45+1.6?null:larg}; // lojtari e shikon 3 deri 8 sekonda
  const src=[],l=await pas(S.say('strategi','biseda2',{g:1.15}),r);src.push(S.vs);
  if(l){q.say(l);let t=0,n=-1,g=0;try{await until(dt=>{t=l.now?l.now():t+dt;shiko(t);const i=l.s.findLastIndex(s=>t>=s[0]-.03);if(i>n){n=i;const s=l.s[i];sub(s[2]?'Strategi':'Në telefon',s[3],Math.min(6,s[1]-s[0]+.4));q.play(s[2]?'talk2':'idle',.4);g=t}else if(n>=0&&l.s[n][2]&&t-g>7){g=t;q.play(pick(['talk','talk2','plead']),.6)}return t>=l.d+.1})}catch(x){src.forEach(s=>{try{s?.stop()}catch{}});throw x}}
  tel(0);q.play('idle',.5);q.look=V(0,1.6,1.3);W.yaw=0;W.yawK=0;S.play('crk2',{g:.4});W.shake=.6;W.ride=1;S.loop('lift',.6);S.loop('room',.16);tip('Lifti u nis prapë.',2.5);await sleep(.8)}
// Qinani (id: hamiti) e Xhaviti: vijnë bashkë, ndalen në gjysmë të rrugës ta ndezin cigaren, pastaj vazhdojnë bisedën deri te dera. Dëgjohen vetëm ata dhe shkrepsa
const ndaj=(l,k)=>{const S_=l.s.filter(s=>s[2]==k),mb=t=>S_.some(s=>t>=s[0]-.05&&t<=s[1]+.05),v=[];for(let i=0;i<l.v.length;i+=3)if(mb((l.v[i]+l.v[i+1])/2))v.push(l.v[i],l.v[i+1],l.v[i+2]);const o=Object.create(l);o.v=v;return o};
async function ciftiVjen(p,e){
  const r=run,q=p.shoku,P=p.root.position,K=q.root.position,A2=[p,q],zN=-3.7,zD=-1.05,EM=['hamiti','xhaviti'];let c=null,flet=0,fund=0,sh=['t','t'],T0=0;
  P.set(-.33,0,-7.3);K.set(.33,0,-7.42);for(const w of A2){w.root.visible=true;w.root.rotation.y=0;w.known=1;w.qete=1;w.face={...CALM};w.play('walk',0,1,w==p?0:.6);w.look=V(0,1.5,3)}
  const C=cifti(p,q,W.s,W);p.shoket=q.shoket=C;shok=[q];p.root.updateMatrixWorld();q.root.updateMatrixWorld();
  // ku shikon secili: t tjetrin, p përpara, f flakën, l lojtarin
  const drejt=[V(0,0,0),V(0,0,0)],shiko=dt=>{if(r!==run||p.gone||q.gone){movers.delete(shiko);return}T0+=dt;A2.forEach((w,i)=>{const o=A2[1-i],m=sh[i],T_=drejt[i];if(m=='l'){w.look=null;return}if(m=='t'){o.b.Head.getWorldPosition(T_);T_.y+=.05}else if(m=='f')T_.copy(C.maja).setY(C.maja.y-.06);else T_.set(w.root.position.x*.6,1.42,w.root.position.z+4);w.look=T_})};movers.add(shiko);
  await pas(S.gatit('xhaviti'),r);S.loop('room',0);S.loop('buzz',0);S.loop('boil',0);await doors(0);
  act.let=lejo(2,()=>c='let');act.shut=()=>{c='shut';for(const w of A2){w.halt=true;w.mv=(w.mv||0)+1}/* dera mbyllet menjëherë, edhe kur janë ende larg */};act.ask=null;$('let').disabled=false;btn(['let','shut']);
  const ik=()=>c=='shut',pr=f=>until(dt=>ik()||f(dt)),fol=async(key,seg)=>{const l=await pas(S.say('xhaviti',key,{k:1,g:1.45}),r);if(!l||ik())return;p.say(ndaj(l,0));q.say(ndaj(l,1));let t=0,n=-1;await pr(dt=>{t=l.now?l.now():t+dt;const i=l.s.findLastIndex(s=>t>=s[0]-.03);if(i>n){n=i;const s=l.s[i];flet=s[2];sub(H[EM[s[2]]][0],s[3],Math.min(4,s[1]-s[0]+.45));seg?.(i,s)}return t>=l.d})};
  const ec=(w,x,z,a)=>walk(w,x,z,'walk',.96,a).then(()=>w.halt||w.play('idle',.4));
  // rruga e parë: "Vallah bre Xhavit, po ta qes një cigare a"
  sh=['p','p'];C.pas(1.0,()=>C.nxjerr());await Promise.all([fol('p1',i=>{sh=i?['t','t']:['t','p']}),ec(p,-.28,zN),ec(q,.28,zN)]);
  if(!ik()){await Promise.all([turn(p,.95),turn(q,-.95)]);sh=['t','t'];W.zoom=.95;C.jep(()=>{ik()||S.say('xhaviti','shkrepsa',{k:1,g:1.5})});let t=0;await pr(dt=>{t+=dt;sh=t>1.2&&t<4.3?['f','f']:['t','t'];q.face=t>2.8&&t<4.1?{...CALM,squint:.35,browDown:.25}:{...CALM};return t>4.7});W.zoom=0}
  // rruga e dytë: biseda vazhdon gjatë ecjes, te dera dhe, nëse hyjnë, në lift
  let zeri=null,ardhur=0,brenda=0,g=0;const gj=()=>{if(ardhur&&!brenda)A2.forEach((w,i)=>w.play(i==flet&&!fund?'talk2':'idle',.45))};
  if(!ik()){sh=['t','t'];zeri=fol('p2',(i,s)=>{gj();sh=s[2]?['t','t']:i%3==2?['l','t']:['t','t'];if(i==1||i==7)C.pi();if(brenda)kthe()}).then(()=>{fund=1;if(!brenda)gj()});zeri.catch(()=>{});await pr(dt=>(g+=dt)>.55)}
  const kthe=()=>{W.yaw=flet?-.48:.48;W.yawK=3;W.tI=6};
  if(!ik()){await Promise.all([ec(p,-.36,zD,.55),ec(q,.36,zD,-.55)]);ardhur=1;gj();near=1;W.zoom=.22;W.tI=22;let w=0,k=0;
    await pr(dt=>{if(fund){w+=dt;k+=dt;if(k>.1&&k-dt<=.1)sh=['l','l'];if(k>6.5){k=.2;C.pi()}}return c=='let'||w>25})}
  near=0;btn([]);W.zoom=0;const buze=()=>{S.loop('room',.16);S.loop('buzz',.05)};
  if(c=='let'){
    if(G.zb){C.pusho();walk(q,SHT[W.k][0]*-.98,-2.15,'walk',1,0).then(()=>q.play('idle',.4)).catch(()=>{});await zbresin(r,p)}
    ins.forEach(prapa);ins=[];C.pusho();sh=['p','p'];brenda=1;S.brenda('xhaviti');for(const w of A2){w.halt=false;w.setEnv(W.env0,.9)}
    const hy=(w,s)=>walk(w,s*.20,.05,'walk',1).then(()=>zeVendin(w,s));await Promise.all([hy(p,-1),sleep(.45).then(()=>hy(q,1))]);
    cur=null;shok=[];ins.push(p,q);for(const w of A2){w.told=1;w.qete=0}G.saved.push(...EM);G.jashte=G.jashte.filter(x=>!EM.includes(x.id));G.hp=Math.min(100,G.hp+4);hud();await doors(1);S.muffle(1);
    if(!fund){S.loop('lift',.16);sh=['t','t'];kthe();await zeri;await sleep(.35)}
    movers.delete(shiko);for(const w of A2)w.look=V(0,1.6,1.3);W.yaw=0;W.yawK=0;W.tI=15;S.loop('lift',.6);buze();tip('Qinani dhe Xhaviti hynë bashkë.',3);return}
  S.cut('xhaviti');C.pusho();C.ft.kT=0;const was=P.z>-1.6;for(const w of A2){w.sp=null;w.halt=true;w.play('idle',.3);w.face={browUp:1,frown:.6,wide:.5}}sh=['l','l'];await doors(1,1);S.muffle(1);buze();
  if(was)for(let i=0;i<3;i++){S.play(pick(['kn1','kn2','kn3']),{k:1,g:1.1});W.shake=.25;W.off[0]=.5;await sleep(.42);W.off[0]=0}
  G.lost++;humb(p,e,'Qinani dhe Xhaviti ishin njerëz. I humbe të dy.');await sleep(.4);S.var('hu',5,{k:1});zo(null,'rz',{g:.75});zo(null,'mz',{g:.7,d:.5});p.root.visible=q.root.visible=false;await sleep(1.5)
}
// Cima dhe Dreni: vijnë bashkë nga fundi i korridorit; Cima tregon gjithë rrugës, Dreni vetëm dëgjon e tund kokën
async function cimaVjen(p,e){
  const r=run,q=p.shoku,P=p.root.position,K=q.root.position,A2=[p,q],zD=-1.05,EM=['cima','dreni'];let c=null,fund=0,brenda=0,ardhur=0,pj=-1,T0=0,tj=0,po=0,sy=0,za=-9,kt=0;
  P.set(-.40,0,-10.7);K.set(.40,0,-10.52);for(const w of A2){w.root.visible=true;w.root.rotation.y=0;w.known=1;w.qete=1;w.face={...CALM};w.play('walk',0,1,w==p?0:.5)}p.face={...GAZ};shok=[q];p.root.updateMatrixWorld();q.root.updateMatrixWorld();
  const D=tregimi(p,q),Q=trupi(q),kP=V(0,0,0),kQ=V(0,0,0);D.baza(.42);Q.ba=-.24;
  // Cima i flet Drenit, jo neve: gjoksi e koka i rrinë kah ai, vetëm një herë e shikon rrugën para këmbëve.
  // Dreni e shikon Cimën, tund kokën pas çdo fjalie dhe e shikon lojtarin vetëm kur tregimi ka mbaruar
  const shiko=dt=>{if(r!==run||p.gone||q.gone){movers.delete(shiko);return}T0+=dt;tj=Math.max(0,tj-dt);
    if(!kt&&!brenda&&P.z>zD-.22){kt=1;D.baza(.16);Q.ba=-.10;Q.vendos([])}
    const ec=!kt&&!brenda,t=D.syte();if(t)kP.copy(t);else if(ec&&za>1.12&&za<1.6)kP.set(P.x+.3,.3,P.z+1.6);else{q.b.Head.getWorldPosition(kP);kP.y+=.03}p.look=kP;
    if(sy&&fund&&!brenda&&T0%5.2<3.6){q.look=null;q.lookS=0;return}
    if(ec&&(pj<0||(T0%6.2)>5.1))kQ.set(K.x,.55,K.z+2.5);else{p.b.Head.getWorldPosition(kQ);kQ.y+=.02}kQ.y-=.34*Math.max(0,Math.sin((1.1-tj)*Math.PI*2/.55))*(tj>0?1:0);q.look=kQ;q.lookS=tj>0?11:0};movers.add(shiko);
  await pas(S.gatit('cima'),r);S.loop('room',0);S.loop('buzz',0);S.loop('boil',0);await doors(0);
  act.let=lejo(2,()=>c='let');act.shut=()=>{c='shut';for(const w of A2){w.halt=true;w.mv=(w.mv||0)+1}/* dera mbyllet menjëherë, edhe kur janë ende larg */};act.ask=null;$('let').disabled=false;btn(['let','shut']);
  const ik=()=>c=='shut',pr=f=>until(dt=>ik()||f(dt)),kthe=()=>{W.yaw=.48;W.yawK=3;W.tI=6};
  const fol=async()=>{const l=await pas(S.say('cima','rruga',{k:1,g:1.45}),r);if(!l||ik())return;p.say(l);D.nis();Q.nis();Q.vendos([]);let t=0;await pr(dt=>{za=t=l.now?l.now():t+dt;const i=l.s.findLastIndex(s=>t>=s[0]-.03),s=l.s[i];if(i>pj){pj=i;po=0;sub('Cima',s[3],s[1]-s[0]+.45)}if(s&&!po&&t>s[1]+.05){po=1;tj=1.1;q.face={...CALM,browUp:i%3==2?.5:.25,smile:i>6?.35:.1}}D.fol(t,dt,l.a);if(D.fytyra)p.face=D.fytyra;return t>=l.d})};
  const ec=(w,x,a)=>walk(w,x,zD,'walk',.93,a).then(()=>w.halt||w.play('idle',.4));
  const zeri=fol().then(()=>{fund=1;D.ul();p.face={...GAZ,smile:1.6,jaw:.10};if(ardhur&&!brenda)p.play('idle',.5)});zeri.catch(()=>{});
  await Promise.all([ec(p,-.42,1.02),ec(q,.42,-.62)]);
  if(!ik()){ardhur=1;near=1;W.zoom=.22;W.tI=22;let w=0;await pr(dt=>{if(fund){w+=dt;sy=w>.5}return c=='let'||w>25})}
  near=0;btn([]);W.zoom=0;const buze=()=>{S.loop('room',.16);S.loop('buzz',.05)};
  if(c=='let'){
    if(G.zb){D.ngusht(.5);walk(q,SHT[W.k][0]*-.98,-2.15,'walk',1,0).then(()=>q.play('idle',.4)).catch(()=>{});await zbresin(r,p)}
    ins.forEach(prapa);ins=[];brenda=1;S.brenda('cima');for(const w of A2){w.halt=false;w.setEnv(W.env0,.9)}
    /* sa i tregon ende, në lift rrinë të kthyer kah njëri-tjetri; pastaj si të gjithë */D.ngusht(.22);D.majta(0);if(!fund){D.baza(.36);Q.ba=-.20;Q.vendos([])}
    const hy=(w,s)=>walk(w,s*.20,.05,'walk',1).then(()=>{if(w==p){D.baza(.12);if(!fund)kthe()}else{Q.ba=-.08;Q.vendos([])}return zeVendin(w,s,fund?.75:1.2)}).then(()=>{if(w==p){D.ngusht(.80);D.majta(1)}});/* Dreni hyn i pari, që Cima ta ketë para syve */await Promise.all([sleep(.2).then(()=>hy(q,1)),sleep(1.05).then(()=>hy(p,-1))]);
    cur=null;shok=[];ins.push(p,q);for(const w of A2){w.told=1;w.qete=0}G.saved.push(...EM);G.jashte=G.jashte.filter(x=>!EM.includes(x.id));G.hp=Math.min(100,G.hp+4);hud();await doors(1);S.muffle(1);
    if(!fund){S.loop('lift',.16);await zeri;await sleep(.35)}
    movers.delete(shiko);D.fund();Q.ul();for(const w of A2)if(Math.abs(face(w.root.rotation.y))>1)turn(w,w==p?.75:-.75).catch(()=>{});for(const w of A2){w.lookS=0;w.look=V(0,1.6,1.3)}p.face={...GAZ,smile:.7};W.yaw=0;W.yawK=0;W.tI=15;S.loop('lift',.6);buze();tip('Cima dhe Dreni hynë bashkë.',3);return}
  S.cut('cima');D.fund();Q.ul();movers.delete(shiko);const was=P.z>-1.6;for(const w of A2){w.look=null;w.lookS=0;w.sp=null;w.halt=true;w.play('idle',.3);w.face={browUp:1,frown:.6,wide:.5}}await doors(1,1);S.muffle(1);buze();
  if(was)for(let i=0;i<3;i++){S.play(pick(['kn1','kn2','kn3']),{k:1,g:1.1});W.shake=.25;W.off[0]=.5;await sleep(.42);W.off[0]=0}
  G.lost++;humb(p,e,'Cima dhe Dreni ishin njerëz. I humbe të dy.');await sleep(.4);S.var('hu',5,{k:1});zo(null,'rz',{g:.75});zo(null,'mz',{g:.7,d:.5});p.root.visible=q.root.visible=false;await sleep(1.5)
}
// Esati: ikën nga një zombi me këmbë të lënduara, i bërtet, dhe duhet lënë brenda e mbyllur dera para se të arrijë zombi
async function esatiVjen(p,e){
  const r=run,z=p.zombi,P=p.root.position,K=z.root.position,b=Z.z6,zD=-.92;let c=null,on=1,gr=2.5,sd=0;
  P.set(-.26,0,-7.6);K.set(.42,0,-9.5);for(const w of[p,z]){w.root.visible=true;w.root.rotation.y=0}p.known=1;p.play('fast',0);p.face={...FEAR,wide:.4};shok=[z];
  const zv=b.r*z.clip('z_drag').v*z.leg*100/z.clip('z_drag').leg;z.play('z_drag',0,b.r,1);z.look=V(0,0,0);z.face={...DEADF};z.lookW=.8;p.root.updateMatrixWorld();z.root.updateMatrixWorld();
  // zombi zvarritet pas tij gjithë kohës
  const zvarr=dt=>{if(r!==run||z.gone||!on){movers.delete(zvarr);return}const T_=ins.includes(p)?V(0,0,0):P;K.z=Math.min(K.z+zv*dt,-.62);K.x+=((K.z>-3?T_.x*.6:.42)-K.x)*dt*.25;sd+=zv*dt;if(sd>.42){sd=0;step(z,.5)}(ins.includes(p)?W.c:p.b.Head).getWorldPosition(z.look);z.reach[1]+=((T_.z-K.z<2.2&&T_!==P||P.z-K.z<2.2?.8:0)-z.reach[1])*dt*2;z.rt[1].set(K.x*.5,1.42,K.z+.62);if((gr-=dt)<0){gr=rnd(1.6,3.2);zo(z,['gz','gz','hz','bz'],{g:.8})}};movers.add(zvarr);
  await pas(S.gatit('esati'),r);S.loop('dread',.20,1);await doors(0);act.let=()=>c='let';act.shut=()=>c='shut';act.ask=null;$('let').disabled=false;btn(['let','shut']);tip('Esatin po e ndjek një zombi!',4);
  const l=await pas(S.say('esati','ik',{k:1,g:1.5}),r);if(l)p.say(l);const D=l?l.d:3.3,m2=l?.s[1]?.[0]??2,anash=V(0,0,0);let t=0,n=-1,fz=0,s2=0,w=0,kapur=0;const gi=qortimi(p);
  await until(dt=>{t=t<D&&l&&l.now?l.now():t+dt;if(l&&t<D){const i=l.s.findLastIndex(s=>t>=s[0]-.03);if(i>n){n=i;const s=l.s[i];sub('Esati',s[3],s[1]-s[0]+.5)}}
    let v=0,a=0;const te=P.z>=zD;
    if(t<m2-.12)v=1.5;else if(t<D+.1){if(fz<1){fz=1;p.play('nerv',.3);gi.ngrit()}a=1.95}else if(!te){if(fz<2){fz=2;gi.ul();p.play('fast',.25,1.12)}v=1.7}
    if(v){P.z=Math.min(zD,P.z+v*dt);P.x*=1-dt*(P.z>-3?.7:.12);s2+=v*dt;if(s2>.74){s2=0;step(p,v)}}else if(te&&fz<3){fz=3;p.play('pant',.35);near=1;W.zoom=.6;W.tI=24}
    p.root.rotation.y+=face(a-p.root.rotation.y)*Math.min(1,dt*(fz==1?7:9));
    // shikon mbrapa mbi sup sa vrapon, zombin kur i bërtet, lojtarin te dera
    const pas_=fz==0&&t>.15&&t<1.35||fz==2&&(t*1.1%1)<.35||fz==3&&(t%3.4)<.9;if(fz==1)z.b.Head.getWorldPosition(anash);else anash.set(P.x+2,1.6,P.z+.5);p.look=fz==1||pas_?anash:null;p.lookS=pas_||fz==1?9:6;
    if(fz==3)w+=dt;if(P.z-K.z<.72&&fz==3){kapur=1;return 1}return c=='shut'||c=='let'&&fz==3});
  near=0;btn([]);W.zoom=0;gi.ul();p.lookS=0;
  const mbaro=()=>{on=0;movers.delete(zvarr);z.reach=[0,0];z.look=null;S.loop('dread',0,2)};
  if(c=='let'){
    S.brenda('esati');p.look=null;await hyn(p,e,'fast');p.told=1;cur=z;shok=[];let mb=0;act.shut=()=>{if(!mb){mb=1;btn([]);S.play('close',{g:.8})}};btn(['shut']);tip('Zombi po vjen! Mbylle derën!',4);
    await until(dt=>{if(mb)W.door=Math.min(1,W.door+dt/.9);return W.door>=1||K.z>=-.64&&W.door<.84});btn([]);
    if(W.door>=1&&K.z<-1.7){mbaro();W.tI=11;S.muffle(1);S.loop('lift',.6);await sleep(.5);zo(z,'dz',{g:.8});zo(z,'rz',{g:1.1,d:.15});tip('Esati shpëtoi. Zombi mbeti jashtë.',3.5);await sleep(.7);z.root.visible=false;return}
    mbaro();await assault(z,b.v,b.hits,b.n,!mb,false);return}
  if(kapur){ // zombi e zuri para derës
    W.flick=0;W.hallT=0;S.play('snap');S.cut('esati');await sleep(.35);S.var('hu',5,{k:1,g:1.1});zo(z,'rz',{g:.9});zo(z,'mz',{g:.8,d:.35});await sleep(.75);p.root.visible=false;G.lost++;G.q=0;tip('Vonove shumë. Zombi e zuri Esatin.');mbaro();shok=[];cur=z;p.dispose();K.set(0,0,-1.75);W.hallT=1;await sleep(.25);await assault(z,b.v,b.hits,b.n,true);return}
  // e la jashtë
  S.cut('esati');p.sp=null;p.face={browUp:1,wide:.8,frown:.6,stretch:.5,jaw:.2};await doors(1,1);S.muffle(1);mbaro();p.play('run',.2);for(let i=0;i<4;i++){await sleep(i?.34:.5);S.play(pick(['kn1','kn2','kn3']),{k:1,g:1.15});W.shake=.25;W.off[0]=.5;await sleep(.10);W.off[0]=0}
  humb(p,e,'Esati ishte njeri. E humbe.');await sleep(.5);S.var('hu',5,{k:1,g:1.1});zo(z,'rz',{g:.9,d:.25});zo(z,'mz',{g:.8,d:.7});p.root.visible=z.root.visible=false;await sleep(1.6)
}
// ---------- vendet në lift: kur është plot, lojtari zgjedh kush zbret nga shkallët
const SHT={banesa:[-1,-6.4],spital:[-1,-4.9],zyra:[1,-5.6],bodrum:[-1,-6.6]}; // dhoma anësore ku janë shkallët
const hyrja=id=>G.deck?.findLast((e,i)=>e.id==id&&i<=G.i&&e.k!='M'&&e.k!='B')||{k:'H',id},shkP=id=>id=='strategi'&&meFemije()?1:gjasa(id,Math.min(G.i,N0-1),G.saved.some(x=>x!=id&&AF[x]?.[0]=='shkall')),shkT=id=>{const p=shkP(id);return'Gjasat nga shkallët: '+(ka('biznesi')&&id!='biznesi'?Math.round(p*100)+'%':p>=.66?'të mira':p>=.42?'mesatare':'të pakta')};
const rreshtat=id=>[id=='strategi'&&meFemije()&&['gj','Me dy fëmijët e vet'],G.inf[id]?.di&&['kq','I kafshuar '+mkKu(hyrja(id))],G.sher.includes(id)&&['gj','U shërua'],G.nx.includes(id)&&['kq','Zbret në katin tjetër'],['gj',shkT(id)]].filter(Boolean);
// hap fletën; loja ndalet derisa lojtari vendos
async function hapFleten(o){if(ndal||!G.on)return null;const r=run;ngri(true);const q=await fleta([...G.saved].reverse().map(id=>o.jo?.(id)||{id,rr:rreshtat(id)}),o);ngri(false);return r===run?q:null}
const kushZbret=m=>hapFleten({t:'Lifti është plot',p:m>1?'Duhen dy vende. Zgjidhi dy veta që zbresin nga shkallët.':'Zgjidhe kush zbret nga shkallët, që të hyjë tjetri.',n:m,x:'Kthehu',jo:id=>id=='zekri'&&{id,jo:1,rr:[['','Po doli, nuk lirohet asnjë vend.']]},bt:[{k:'dil',kq:'kq',po:z=>z.length==m,t:z=>z.length==m?(m>1?'Zbresin ':'Zbret ')+lidh(z.map(emri)):m>1?'Zgjidh dy veta':'Zgjidh dikë'}]}).then(q=>q&&q.k=='dil'?q.z:null);
// butoni "Lëre brenda": kur s'ka vend, së pari zgjidhet kush zbret; po u kthye lojtari, vendimi mbetet i hapur
const lejo=(n,ok)=>async()=>{const m=G.saved.length+n-vend();if(m<=0){G.zb=null;return ok()}if(lejo.po)return;lejo.po=1;const L=await kushZbret(m).finally(()=>lejo.po=0);if(L){G.zb=L;ok()}};
// figura e dikujt që është në lift; kush rri prapa lojtarit ngarkohet prapë
async function figura(id,r){const th=id=='strategi'&&meFemije()?merrFemijet(r,1).catch(()=>[]):null,p=ins.find(q=>q.e.id==id);if(p){ins.splice(ins.indexOf(p),1);dalin.add(p);p.mbaj?.lesho();p.shtyn=0;p.th=th;return p}
  const q=await prov(()=>human(hyrja(id),r,1),r);chk(r);const s=ins.some(x=>x.root.position.x>0)?-1:1;q.root.position.set(s*.55,0,KZ+.42);q.root.rotation.y=Math.PI;q.root.visible=true;q.setEnv(W.env0,.9);q.known=1;q.face={...CALM};q.play('idle',0);dalin.add(q);q.th=th;return q}
// del nga lifti dhe ecën te shkallët; kthehet sapo ka kaluar derën, ecjen e vazhdon vetë
async function zbret(id,r,Q,keq){const p=await Q,ec=keq?'hurt':'fast',TH=await p.th||[];p.th=null;chk(r);const P=p.root.position,[a,z]=SHT[W.k];G.saved=G.saved.filter(x=>x!=id);hud();p.look=null;p.halt=false;if(!keq){p.face={browUp:.7,frown:.45,upUp:.1};talk(p,'dl',{gap:0}).catch(()=>{})}else zo(p,'bz',{g:.8});await sleep(.5);p.look=V(a*.8,1.5,-9);
  const dil=async(p,v)=>{const P=p.root.position;await walk(p,cl(P.x*.3,-.22,.22),.02,ec,v);chk(r);p.setEnv(null,1);const w=walk(p,a*.62,z+.55,ec,v).then(()=>walk(p,a*2.1,z,ec,v)).then(()=>{p.root.visible=false;dalin.delete(p);p.dispose()});w.catch(()=>{});await until(()=>P.z<-1.75||p.gone,r)};
  /* fëmijët e Strategit i shkojnë menjëherë pas */const s0=P.x>0?-1:1;await Promise.all([dil(p,1),...TH.map(async(k,i)=>{k.root.position.set((i?-s0:s0)*.52,0,KZ+.42+i*.2);k.root.rotation.y=Math.PI;k.root.visible=true;k.setEnv(W.env0,.9);k.look=V(a*.8,1.2,-9);k.face={...FF.t};k.play('idle',0);dalin.add(k);await sleep(.45+i*.5);await dil(k,i?1.35:1.25)})])}
// kush zbret: i shëndoshi provon nga shkallët; i kafshuari s'arrin askund dhe lojtari e merr vesh çka fshihte
// rastësia: në lojën e ditës varet nga kati dhe personi, që të jetë e njëjtë për të gjithë
function rasti(k){if(!G.dita)return Math.random();if(G.rI!==G.i){G.rI=G.i;G.rN=0}return fara(G.dita+'|'+(k??G.i+'|'+G.rN++))()}
function largo(id){const I=G.inf[id];G.nx=G.nx.filter(x=>x!=id);if(!I){G.shk.push({id,i:G.i,ok:rasti('sh'+id)<shkP(id)?1:0});return''}delete G.inf[id];arrit('kolla');G.nxj.push(id);G.h=G.h.slice(0,I.i0)+'1'+G.h.slice(I.i0+1);return emri(id)+' e fshihte kafshimin '+mkKu(hyrja(id))+'.'}
async function zbresin(r,p){const L=G.zb;G.zb=null;if(!L?.length)return;const[a]=SHT[W.k],F=L.map(id=>figura(id,r));F.forEach(f=>f.catch(()=>{}));btn([]);W.zoom=0;W.flick=.03;const vis=ins.length<2&&L.length==1;S.pre('ti',2);
  if(p){p.halt=false;if(!p.tel)p.look=null;walk(p,-a*.70,-1.42,'walk',1,-a*-.35).then(()=>p.play('idle',.4)).catch(()=>{})}
  const q=await Promise.race([F[0],sleep(.05).then(()=>0)]);if(q){W.yaw=q.root.position.x>0?-.45:.45;W.tI=9}await talk(null,pick(['dl1','dl2']),{gap:0});W.yaw=0;W.tI=22;
  let ks='';for(const[i,id]of L.entries()){const k=(G.inf[id]?.st||0)>2;ks+=largo(id)+' ';await zbret(id,r,F[i],k)}ks=ks.trim();const E_=L.map(emriF);tip(ks||lidh(E_)+(L.length>1?' po zbresin':' po zbret')+' nga shkallët.',ks?4.5:3)}
// njeriu hyn dhe zë vend në lift
const vendi=()=>{const s=ins.length&&ins[ins.length-1].root.position.x>0?-1:1,old=ins.find(q=>Math.sign(q.root.position.x)==s);if(old){ins.splice(ins.indexOf(old),1);prapa(old)}return s};
// lifti është i ngushtë: ai që ishte aty ecën prapa lojtarit, ku nuk shihet më
const dalin=new Set();function prapa(p){S.drop(p.id);dalin.add(p);p.shtyn=0;p.mbaj?.lesho();p.ec?.liro();p.look=null;p.lookW=0;p.halt=false;walk(p,(p.root.position.x>0?1:-1)*.72,CD-.3,'walk',1.15).catch(()=>{}).then(()=>{dalin.delete(p);p.dispose()})}
async function hyn(p,e,ec='walk'){if(e.id!='strategi')talk(null,pick(['in1','in2']),{gap:0}).catch(()=>{});const side=vendi();
  p.halt=false;p.setEnv(W.env0,.9);await walk(p,side*.14,.1,ec,1);await zeVendin(p,side);p.look=V(0,1.6,1.3);cur=null;p.face={...CALM};p.known=1;ins.push(p);G.saved.push(e.id);if(e.k=='F'&&!e.sh)G.inf[e.id]={i0:G.i,st:0,di:e.gjet?1:0};if(e.id=='infermierja'&&!G.sk){G.sk=1;G.kuti++}G.jashte=G.jashte.filter(x=>x.id!=e.id);if(e.again)G.lost=Math.max(0,G.lost-1);G.hp=Math.min(100,G.hp+2);hud();afTip(e.id)}
// çka di të bëjë kush sapo hyri
const GATI=/dera|forca|shtyn|genj|pyetje|koha|degjo|shkall|gjasa|lutja|vend|mjek|shenja|bateri|kush|rryma|shkrepsa|zeri|korridor/,afTip=id=>{if(GATI.test(AF[id][0]))tip(emri(id)+'. '+AF[id][1]+'.',4.5)};
// e çara e derës: hapet nga goditjet dhe mbetet qashtu qysh ka mbetur, edhe kur lifti zbret; vetëm Besimi e ndreq
const cara=()=>W.gap=G.cara=Math.max(G.cara||0,G.hp<55?(55-G.hp)/55*.075:0);
async function stop(r){
  femijetPrapa();let e=G.deck[G.i];const fl=N0-G.i;W.ride=1;W.yaw=0;S.loop('lift',.6);S.muffle(1);if(ka('puntori')&&ins.every(q=>q.id!='puntori'||q.told)){G.hp=Math.min(100,G.hp+3);G.cara=0;hud()}cara();W.tI=15;
  const zp=e.k=='J'?JH.zgjidhe(e):null;if((e.k=='B'||e.k=='D'||zp?.t==2)&&G.i){const d=['vajza','dreni','strategi'].find(ka);if(d)sleep(1.4).then(()=>tip((d!='strategi'?emri(d)+' dëgjon rrënkime':'Strategin e lajmëruan')+(e.k=='D'?': në katin tjetër zombitë janë larg derës.':': në katin tjetër ka zombi.'),4)).catch(()=>{})}
  const k=themeAt(G.i),mk=prov(async()=>{await pas(W.theme(k),r);return zp?(zp.t==1?human(hyrja(zp.id),r):beast(e,r)):make1(e,r)},r);ng++;mk.catch(()=>{}).then(()=>ng--);zerat(e,zp);S.pre('ti',1);if(G.i)S.pre('ti',2);const nx=G.test?null:G.deck[G.i+1];if(nx){mk.then(()=>Promise.all(MS(nx).map(geo))).then(async L=>{zerat(nx);for(const u of L.flatMap((g,i)=>texList(g,MS(nx)[i]))){if(r!==run)return;if(!packed(u))await fetch(U(u)).then(q=>q.blob())}}).catch(()=>{});if(themeAt(G.i+1)!=k)W.corridor(themeAt(G.i+1)).catch(()=>{})}
  if(G.i&&G.i==G.ng){G.ng=0;await strategiNeLift(r)}
  else if(ins.some(p=>p.id=='zekri'&&!p.told))await zekriFlet(r);
  else if(ins.some(p=>!p.told)){const q=ins.findLast(p=>!p.told);q.told=1;await sleep(.8);W.yaw=q.root.position.x>0?-.48:.48;W.tI=6;await sleep(.75);q.look=null;await talk(q,'ride',{clip:'talk2',g:1});q.play('idle',.5);
    if(q.id=='puntori'){S.play('tool');G.hp=Math.min(100,G.hp+35);W.resetDoor();G.cara=0;for(let i=100;i>G.hp+8;i-=14)W.dent(.5);hud();tip('Besimi e rregulloi derën: +35%')}W.yaw=0;await sleep(.5)}
  else{if(G.i>2&&Math.random()<.45)setTimeout(()=>r===run&&S.play(pick(['fa1','fa2','cry','crk1','crk2']),{k:0,g:.5}),700);if(G.i>0&&Math.random()<.6)zo(null,['gz','gz','rz','hz','dz','sz'],{g:rnd(.7,1.1),d:rnd(.1,1.2)});await sleep(1.9)}
  if(G.saved.length&&(!G.test||BRT[G.test])){await BR.rruga(e,r);chk(r);W.tI=15;W.yaw=0}
  await until(()=>W.ud!=1);G.floor=fl;W.show(fl,'v');hud();const wt=setTimeout(()=>r===run&&tip('Po ngarkohet kati…',9),4500);const p=cur=await mk.finally(()=>clearTimeout(wt));chk(r);W.hallT=e.k=='B'?.55:1;W.flick=e.k=='B'?.45:G.i>14?.12:.03;S.loop('boil',k=='bodrum'?.22:0);
  await until(()=>W.mberrij());await sleep(.35);W.ride=0;S.loop('lift',.0);S.play('ding',{g:.7});W.show(fl);W.shake=.3;await sleep(.5);S.muffle(0);W.tI=30;W.root=null;if(e.dr)await TR.ndalet(r);if(e.k=='J')await JH.kati(p,e,r);else if(e.k=='D'){shok=[p.shoku];await KR.kati(p,e,r)}else if(e.k=='B')await(e.dr?TR.zombi(p,e,r):attack(p,e));else if(e.id=='strategi')await(e.s2==2?femijetVjen:strategiVjen)(p,e);else if(e.id=='xhaviti')await ciftiVjen(p,e);else if(e.id=='esati')await esatiVjen(p,e);else if(e.id=='cima')await cimaVjen(p,e);else{if(!e.dr)await BR.nxirri(r);await caller(p,e)}chk(r);TR.kthe();await sleep(.4);for(const q of shok)q.dispose();shok=[];if(cur){cur.dispose();cur=null}if(!ins.some(p=>p.id==e.id))S.drop(e.id);if(e.s2==2)S.drop('femijet');if(zp&&!ins.some(p=>p.id==zp.id))S.drop(zp.id)
}
// zërat që duhen në një kat, merren para se të hapet dera
function zerat(e,z){if(e.k=='J'){if(z){S.pre(z.id);S.pre(z.id,2)}}else if(e.k=='D')return;else if(VET.has(e.id))S.pre(e.s2==2?'femijet':e.id);else if(e.k!='B'){S.pre(e.id);S.pre(e.id,1)}else if(Z[e.id].say)S.pre(e.id)}
// ---------- dikush pret
async function caller(p,e){
  const inf=p.inft,F=e.k=='F',r=run,qs=questions(e.id),qt=n=>S.line('ti',qs[n].q).t;let asked=0,choice=null,busy=0;const P=p.root.position;const terr=e.dr&&TR.on;let tr=null;P.set(rnd(-.35,.35),0,terr?-9.6:inf&&G.i<15?-6.3:-7.4);p.root.rotation.y=0;p.root.visible=true;p.play(inf?'hurt':'walk',0);if(W.door>.02)await doors(0);
  const lie=inf&&e.gj,L=k=>!inf||lie?k:'z'+k,rri=inf&&!lie?['idle']:['nerv','nerv2'];if(e.again)p.known=1;
  act.shut=()=>choice='shut';act.let=lejo(1,()=>choice='let');const pyet=act.ask=async()=>{if(!near||busy||asked>=qs.length||choice)return;busy=1;const n=asked++;$('ask').disabled=true;try{G.pye++;asks(e.id,qs[n].k,!n);await talk(null,qs[n].q,{gap:.1});if(choice)return;if(qs[n].k=='who')p.known=1;const bk=inf?null:pick(['talk','talk2','plead']);await talk(p,L(qs[n].k),{clip:bk});if(!choice){p.play(pick(rri),.5);if((lie||F&&qs[n].k=='bite')&&ka('teuta')&&!p.kapur){p.kapur=1;tip('Teuta: po gënjen!')}}}catch{}busy=0;if(asked<qs.length&&!choice){$('ask').textContent=qt(asked);$('ask').disabled=false}else if(asked>=qs.length)$('ask').textContent='S’ka më pyetje'};
  $('ask').textContent=qt(0);$('ask').disabled=true;$('let').disabled=true;near=0;if(terr){tr=TR.larg(p,e,()=>choice||cur!==p||r!==run);act.ask=tr.pyet}btn(['ask','let','shut']);
  if(e.again)tip(H[e.id][0]+' u kthye. E pate lënë jashtë.');else if(G.i==1)tip('Drita gjen kafshime në trup. Sytë dhe fytyrën shikoji vetë.',7);
  const fast=!inf&&(e.id=='vrapuesja'||e.id=='linda'||Math.random()<.2);
  (async()=>{await walk(p,rnd(-.08,.08),-.86,inf&&G.i<15?'hurt':fast?'run':'walk',inf?.9:1,0);if(choice||cur!==p||r!==run)return;if(terr){act.ask=pyet;$('ask').textContent=qt(0);$('ask').disabled=true}p.play(p.pant?'pant':rri[0],.4);near=1;W.zoom=1;W.tI=22;D.nis(p);if(G.i==0)tip('Mbaje shtypur mbi trup dhe kërko shenja me dritë.',8);else if(ka('infermierja'))sleep(1.5).then(()=>choice||cur!==p||tip('Sara: '+(p.nj?'shikoje mirë '+mkKu(e)+'.':inf?'trupin e ka të pastër. Shikoja fytyrën.':'trupin e ka të pastër.'),4)).catch(()=>{});$('let').disabled=false;busy=1;if(!tr?.tha)await talk(p,L('hi'),{clip:inf?null:'plead'});if(!choice&&r===run)p.play(p.pant?'pant':rri[0],.5);busy=0;if(!choice)$('ask').disabled=false})().catch(()=>{});
  let t=0,wn=0;const lim=(inf?rnd(40,48):58)*ve().koha+(ka('valbona')?14:0)+(ka('cima')?8:0)+(terr?7:0);const c=await until(dt=>{t+=dt;if(!wn&&t>lim-13){wn=1;tip('Vendos! Drita po shuhet.')}if(t>lim-6&&t<lim)W.flick=.5;if(near&&!busy&&!inf&&Math.random()<dt*.12)S.var('pa',3,{k:1,g:.35});if(G.i>1&&!busy&&Math.random()<dt*.045)zo(null,['gz','gz','rz','sz'],{g:.17});if(near&&inf&&!busy&&Math.random()<dt*.16)zo(p,'bz',{g:.6});return choice||(t>lim&&'late')});const slowShut=t>lim-6;S.cut(e.id);S.cut('ti');p.sp=null;
  near=0;btn([]);D.ndal();W.zoom=0;W.flick=.03;const was=P.z>-1.6;
  if(c=='let'){
    await zbresin(r,p);if(!inf){if(F)G.q=0;await hyn(p,e,'fast');await doors(1);S.muffle(1);S.loop('lift',.6);return}
    G.q=0;p.halt=false;talk(null,pick(['in1','in2']),{gap:0}).catch(()=>{});const side=vendi();p.setEnv(W.env0,.9);await walk(p,side*.14,.1,'hurt',1);await zeVendin(p,side);p.look=V(0,1.6,1.3);await doors(1);S.muffle(1);await inside(p,e);return}
  if(c=='shut'){
    if(!inf){p.halt=true;p.face={browUp:1,wide:.8,frown:.6,stretch:.5,jaw:.2};if(!was)talk(null,pick(['no1','no2']),{gap:0}).catch(()=>{});talk(p,'no',{clip:'plead',who:H[e.id][0]}).catch(()=>{});await doors(1,1.0);S.muffle(1);if(was){p.halt=false;for(let i=0;i<3;i++){S.play(pick(['kn1','kn2','kn3']),{k:1,g:1.1});W.shake=.25;W.off[0]=.5;await sleep(.42);W.off[0]=0}}if(F){await sleep(.5);zo(null,'gz',{g:.9});p.root.visible=false;tip(emri(e.id)+' e fshihte kafshimin '+mkKu(e)+'. Mirë bëre.',4.5);await sleep(1.7);return}humb(p,e,e.again?'Prapë e le jashtë: '+H[e.id][0]+'.':H[e.id][0]+' ishte njeri. E humbe.');await sleep(.3);S.var('hu',5,{k:1,g:1.1});zo(null,'rz',{g:.75,d:.25});zo(null,'mz',{g:.7,d:.8});p.root.visible=false;await sleep(1.6);return}
    if(Math.random()<.2&&G.i<9){await doors(1);S.muffle(1);G.killed++;tip((e.again?H[e.id][0]+' ishte kafshuar jashtë. ':'E kape! ')+SIGN[e.sg[0]][1]);await sleep(1.2);return}
    await assault(p,2.2,2,SIGN[e.sg[0]][1],false,!slowShut);return}
  if(inf){tip('MBYLLE DERËN!');await assault(p,2.8,2,SIGN[e.sg[0]][1],true);return}
  W.hallT=0;W.flick=0;S.play('snap');await sleep(.5);sub(H[e.id][0],'JO—',1);S.var('hu',5,{k:1});zo(null,'rz',{g:.85});zo(null,'mz',{g:.7,d:.4});p.root.visible=false;await sleep(.6);G.q=0;if(!e.again&&!F)G.lost++;tip('Vonove shumë. Errësira e mori: '+H[e.id][0]+'.'+(F?' E fshihte kafshimin '+mkKu(e)+'.':''));W.hallT=1;await doors(1,.8);S.muffle(1);await sleep(.8)
}
// i infektuari kthehet në zombi para syve
async function turnZ(p,quick){if(p.dead)return;p.dead=1;p.sp=null;p.tilt=0;p.halt=true;zo(p,'mz',{g:.6});quick||zo(p,'rz',{g:1.1});p.twitch=3;p.fcS=9;p.face={...RAGE};p.jr=.15;p.play('z_angry',.2,1.6);let t=0;const d=quick?.35:.8;const u=p.inf.uTurn;W.flick=.4;W.shake=.4;await until(dt=>{t+=dt;u.value=cl(t/d,0,1);return t>=d});p.halt=false}
// Lugati: vjen ngadalë nga larg sa flet, pastaj vrapon
async function lugatAttack(p,e){
  const b=Z.z5,P=p.root.position;let shut=0;P.set(0,0,-10.9);p.root.rotation.y=0;p.root.visible=true;p.look=null;p.lookW=1;p.face={jaw:.05,browDown:.6,wide:.3};p.play('z_idle',0,.8);p.root.updateMatrixWorld();W.flick=.03;W.hallT=1.15;const drita=()=>{const D=W.pos.z-P.z;W.tI=cl(26*Math.pow(D/2.6,2.3),24,650);W.torch.angle=cl(1.45/D,.15,.40)};drita();await pas(S.gatit('z5'));await doors(0);
  act.shut=()=>{if(shut)return;shut=1;btn([]);S.play('close',{g:.6})};btn(['shut']);tip('Lugati! Mbylle derën para se ta kryejë fjalën!');
  const l=await pas(S.say('z5','hi',{k:1,g:1.5}));if(l)p.say(l);const d=l?l.d:b.say;let t=0,sd=0;
  // merr hov: niset zvarrë dhe nxiton pa u ndalë, që shpejtësinë e plotë ta arrijë bash kur mbaron zëri
  await until(dt=>{t=Math.max(t,l&&l.now?l.now():t+dt);const k=cl(t/d,0,1),v=.3+(b.v-.3)*Math.pow(k,2.3),g=p.gait(v);drita();p.lean=.02+.15*k*k*(3-2*k);P.z+=v*dt;sd+=v*dt;if(sd>g.S/2){sd=0;step(p,v)}if(shut)W.door=Math.min(1,W.door+dt/.9);return t>=d});
  btn([]);S.loop('dread',.30,1);W.flick=.3;await assault(p,b.v,b.hits,b.n,!shut,!!shut,drita);W.torch.angle=.40;S.loop('dread',0,2)
}
async function attack(p,e){
  if(e.id=='z5')return lugatAttack(p,e);
  const b=Z[e.id],P=p.root.position;let shut=0;P.set(b.low?.1:rnd(-.3,.3),0,b.low?-7.4:-9.2);p.root.rotation.y=0;p.root.visible=true;p.look=null;p.lookW=.8;p.play(b.idle||b.c,0,b.low?1.4:1);p.root.updateMatrixWorld();S.loop('dread',.30,1);zo(p,'gz',{g:1.2});await doors(0);act.shut=()=>shut=1;btn(['shut']);if(G.i<8)tip('Zombi! MBYLLE DERËN!');else talk(null,'z1').catch(()=>{});
  const w=rnd(1.1,2.4);let t=0,nz=rnd(.2,.6);await until(dt=>{t+=dt;if((nz-=dt)<0){nz=rnd(.6,1.3);zo(p,['gz','gz','hz','bz'],{g:1.1})}return t>w||shut});btn([]);await assault(p,b.v,b.hits,b.n,!shut);S.loop('dread',0,2)
}
// kush arrin i pari: dera apo zombi. clean: lojtari vendosi me kohë, zombi s'e kap derën
async function assault(p,v,hits,why,wait,clean,cdo){
  const b=Z[p.e.id]||{c:'z_run',r:.55},P=p.root.position;let shut=!wait,snd=0,jam=0;const go=()=>{if(!snd){snd=1;if(W.door<.5)S.play('close',{g:.8})}};act.shut=()=>{shut=1;go()};if(wait)btn(['shut']);else go();
  if(p.inft&&!p.dead)turnZ(p,1).catch(()=>{});p.face={...RAGE};p.fcS=8;zo(p,'rz',{g:1.25});let nz=rnd(.55,.9);p.mv=(p.mv||0)+1;p.halt=false;const far=P.z<-1.4;if(p.gt)p.gait(v);else if(far)p.play(b.c,.25,b.r);else p.play('z_bang',.2,1.5);const edge=b.low?-1.05:-.60;let grace=wait&&!far?1.5:0;W.tI=20;p.sd=0;
  await until(dt=>{grace-=dt;cdo?.();const hold=(clean||grace>0)&&W.door<.84;P.z=Math.min(hold?edge-.3:edge,P.z+(far?v:.9)*dt);P.x*=1-dt*2;p.root.rotation.y*=1-dt*5;if((nz-=dt)<0){nz=rnd(.5,.95);zo(p,['hz','hz','rz','bz'],{g:1.05})}p.sd+=v*dt;if(p.sd>.7&&far){p.sd=0;step(p,v)}if(shut)W.door=Math.min(1,W.door+dt/.9);if(P.z>=edge&&W.door<.84){jam=1;return 1}return P.z>=edge&&W.door>=1||W.door>=1&&P.z>-1.5});
  btn([]);
  W.torch.angle=.40;
  if(jam){ // e kap derën me duar
    if(W.door<.25){await kill(p,p.e.k!='M'?why+' hyri para se të mbyllej dera.':why,'hyri');return}
    W.door=.7;dem(7);ndihmo(1);W.dent(.9,b.low?.6:0);S.zo('dz',{g:1.1});zo(p,'hz',{g:1});W.shake=1;buzz(90);P.z=edge+.1;p.play(b.low?'z_crawl':'z_angry',.15,b.low?1:1.4);W.zoom=.4;talk(null,'h2').catch(()=>{});tip('E kapi derën! Shtype shpejt ose mbaje shtypur.');
    const B=$('push');B.hidden=false;B.className='mash';$('pt').textContent='SHTYJE DERËN!';const sh=ve().shty*(1+.15*sa('shtyn'));let f=.4;held=false;act.push=()=>{f+=.11*sh;W.shake=Math.max(W.shake,.35);buzz(12);if(Math.random()<.4)S.var('sm',4,{g:.4})};let t=0,gr=0;const Ka=p.kapja??=kapja(p,W);Ka.kap(b.low?.62:1.32);
    const ok=await until(dt=>{t+=dt;gr+=dt;f+=dt*((held?.42*sh:0)-.12-(1-G.hp/100)*.12-G.i*.002+ins.length*.03);W.door=.60+.36*cl(f,0,1)+Math.sin(t*30)*.006;$('rf').setAttribute('stroke-dashoffset',1-cl(f,0,1));if(gr>1){gr=0;zo(p,['rz','hz','hz','gz','bz'],{g:.95});if(Math.random()<.6)zo(p,'sz',{g:.8,d:rnd(0,.5)});if(Math.random()<.5)zo(p,'hz',{g:.7,d:rnd(.35,.6)});if(dem(1.2))return'no'}return f>=1?'ok':f<=0?'no':0});act.push=null;
    B.hidden=true;W.zoom=0;Ka.lesho(ok=='no'?.25:.04);if(ok=='no'){ndihmo(0,1);if(G.hp<35){await breach(p,why);return}await kill(p,p.e.k!='M'?why+' e hapi derën me duar.':why,'hyri');return}W.door=1;S.zo('dz',{g:.9});hud()}
  W.door=1;W.tI=11;S.muffle(.75);P.z=b.low?-1.12:-.88;P.x=0;p.lean=0;p.play(b.low?'z_crawl':'z_bang',.2,b.low?1.6:1.5);await siege(p,b,hits,why)
}
// dëmi i derës; njerëzit brenda e mbajnë me ty, prandaj me ta dera dëmtohet më pak
const dem=n=>{G.hp=Math.max(0,G.hp-n*(1+G.i*.02)*[1.3,.85,.52][Math.min(2,ins.length)]*ve().dem*.86**sa('forca'));if(G.hp<1){G.hp=0;if(ka('plaka')&&!G.lutur){G.lutur=1;G.hp=14;tip('Nana Hyrë u lut. Dera mbajti edhe një herë.',4)}}hud();return!G.hp};
// ata brenda afrohen te dera dhe e mbajnë me duar e me trup; pastaj kthehen në vend. frika: dera u hap, zmbrapsen
function ndihmo(on,frika){let v=rnd(0,.06);for(const q of ins){if(!!q.shtyn==!!on)continue;const s=q.root.position.x>0?1:-1,M=q.mbaj??=mbajtja(q,W),E=hapi(q);q.shtyn=on;q.play('idle',.3);
    if(on){q.face={browDown:.6,squint:.4,stretch:.4};E.mbaj(s,()=>q.shtyn&&M.ngjit(s),v,ins.find(x=>x!==q));v+=rnd(.08,.16)}else{q.face=frika?{browUp:1,wide:.9,frown:.4,stretch:.5,jaw:.3}:{...CALM};M.lesho(frika?.3:.5);E.kthehu(s,frika,frika?0:v+rnd(.08,.16));v+=rnd(.12,.25)}}
  if(on&&ins.length&&!G.nd){G.nd=1;tip(ins.map(q=>H[q.e.id][0]).join(' dhe ')+(ins.length>1?' po e mbajnë':' po e mban')+' derën me ty.')}}
// dera u mbyll me kohë: mban vetë, lojtari s'ka çka shtyn
async function siege(p,b,hits,why){
  const P1=p.root.position,me_=ins.length;W.redT=.35;ndihmo(1);S.loop('dread',.32,.6);if(me_)await sleep(.5);
  for(let i=0;i<hits;i++){
    await sleep(me_?rnd(.75,1.15):rnd(.45,.85));zo(p,['hz','hz','rz','gz'],{g:1.3});if(Math.random()<.55)zo(p,'sz',{g:1.2,d:rnd(.2,.4)});if(Math.random()<.4)zo(p,'bz',{g:1.1,d:rnd(.3,.5)});
    const thye=dem(b.d||3.5);for(const q of ins)q.godit=1;W.dent(.4,b.low?rnd(.35,.9):0);W.off=[.4,.4];W.shake=.6;S.zo('dz',{g:.9,r:rnd(.88,1.1)});buzz(30);sleep(.11).then(()=>W.off=[0,0]).catch(()=>{});if(thye){ndihmo(0,1);p.kapja?.lesho();await breach(p,why);return}
    // e çara: nga ajo hyn vetëm dora që e zë vendi
    if(cara()>=.025){if(!b.low)P1.z=-.66;(p.kapja??=kapja(p,W)).fut(b.low?rnd(.5,.75):rnd(1.12,1.42))}hud();if(i==0&&G.hp<50)talk(null,'h1').catch(()=>{})}
  // e mbajnë derisa lifti të niset dhe zombi të mbetet lart
  await sleep(me_?.95:.3);p.kapja?.lesho();await sleep(W.gap>=.025?.42:.1);TR.kthe();W.redT=0;W.ride=1;W.tI=15;S.muffle(1);S.loop('lift',.6);S.loop('dread',0,2);sub('','Dera mbajti. Lifti po zbret.',2);G.killed++;if(p.inft)tip((p.e.again?H[p.e.id][0]+' ishte kafshuar jashtë. ':'Shenja: ')+why);zo(p,['gz','rz'],{g:1.3});if(Math.random()<.6)zo(p,['sz','dz','hz'],{g:.8,d:rnd(.5,.9)});
  let t=0;await until(dt=>{t+=dt;if(W.ud==1)P1.y=W.kor.position.y;return t>1&&W.ud!=1||t>4.5});p.root.visible=false;if(me_)await sleep(.35);ndihmo(0)
}
async function breach(p,why){talk(null,'b1').catch(()=>{});zo(p,'rz',{g:1.2});await sleep(.45);G.hp=0;hud();S.play('break',{g:1.2});S.zo('dz',{g:1});S.play('boom',{g:1});W.powerT=.05;W.redT=1;W.broken=1;W.flyT=0;W.shake=2.2;buzz([200,60,200]);W.zoom=0;p.reach=[0,0];await sleep(.55);await kill(p,p.e.k!='M'?why+' hyri brenda.':why,'dera')}
async function inside(p,e){S.loop('lift',.6);W.ride=1;await sleep(1.5);W.yaw=p.root.position.x>0?-.40:.40;await sleep(.6);if(p.inft)talk(p,'zbite').catch(()=>{});await sleep(1.6);S.play('snap');W.powerT=0;W.torchOn=0;W.ride=0;S.loop('lift',0,.3);S.loop('buzz',0,.1);W.yaw=0;await sleep(1.1);S.play('hb',{g:1});zo(p,'bz',{k:0,g:1.2});await sleep(.95);S.play('hb',{g:1.1});zo(p,'gz',{k:0,g:.7});await sleep(.8);p.dead=1;p.inf.uTurn.value=1;p.root.position.set(0,0,.15);p.root.rotation.y=0;await kill(p,SIGN[e.sg[0]][1],'brenda')}
async function kill(p,why,kod){
  kod=p.e?.id=='z7'?'jehona':W.terr&&kod=='hyri'?'terri':kod;btn([]);$('push').hidden=true;$('tip').classList.remove('on');$('sub').classList.remove('on');Object.assign(W,{hurt:0,zoom:0,torchOn:1,powerT:.3,redT:.8,yaw:0,ride:0,tI:7.5,flick:0,tx:0,ty:0});W.aim.set(0,0);p.root.visible=true;p.halt=true;p.mv=(p.mv||0)+1;p.look=null;p.lookW=1;p.lookS=14;p.tilt=.12;p.dead=1;if(p.inf&&p.inft)p.inf.uTurn.value=1;p.fcS=16;p.face={...RAGE,jaw:1};p.twitch=0;p.play('z_run',.12,1.1);p.setEnv(null,1);
  if(W.door>.35&&!W.broken)W.door=.35;const P=p.root.position,cz=W.pos.z,z0=Math.max(P.z,cz-2.32),hp=V(0,0,0),hq=V(0,0,0);let t=0;P.x=W.pos.x;p.root.rotation.y=0;zo(p,'kz',{k:0,g:1.2});zo(p,'rz',{k:0,g:.6,d:.45});S.play('boom',{g:.9});buzz([300,80,300]);W.shake=1.4;const low=Z[p.e.id]?.low;
  await until(dt=>{t+=dt;const k=cl(t/.36,0,1);P.z=z0+(cz-.5-z0)*k*k;W.pos.y+=(1.63-W.pos.y)*Math.min(1,dt*9);W.shake=Math.max(W.shake,1.25);p.b.Head.getWorldPosition(hp);const c=W.c.position;p.reach=[k,k];p.rt[0].set(c.x+.20,c.y-.20,c.z-.16);p.rt[1].set(c.x-.20,c.y-.24,c.z-.12);if(low)P.y=.0;W.pitch=Math.atan2(hp.y+.07-c.y,Math.max(.3,c.z-hp.z))*k;hq.copy(hp);hq.y+=.13;hq.z+=.1;W.c.worldToLocal(hq);{const d=Math.max(.25,-hq.z-.02),u=1-Math.exp(-dt*11);W.tx+=(cl(.16+(hq.x-.16)/d,-.7,.7)-W.tx)*u;W.ty+=(cl(-.13+(hq.y+.16)/d,-.7,.7)-W.ty)*u}if(t>.5&&Math.random()<dt*7)zo(p,'mz',{k:0,g:.9});return t>1.45});
  S.hush();const r=++run;G.on=false;$('hud').hidden=true;$('fade').classList.add('on');const vr=p.e;setTimeout(async()=>{if(r!==run)return;if(G.test){menu();return}clearAll();W.door=.0;over(false,why,kod,vr)},900);
}
// ---------- fundi
// në katin zero dalin krejt ata që u shpëtuan: së pari dy që janë pranë lojtarit, pastaj një nga një ata që kishin kaluar prapa tij; në fund del edhe ai
// VF: ku rri secili në pamjen e fundit [majtas-djathtas, sa prapa lojtarit]; të llogaritura që edhe në telefon t'u shihet fytyra krejtve
const VF=[[-.50,.36],[.42,.36],[.26,.82],[-.25,.83],[.95,.35],[-.99,.51],[.85,.83],[-.88,.98],[-.50,1.35],[.74,1.38],[-.77,1.76],[.63,2.02],[.08,2.03],[-.42,2.42],[.98,2.45],[.33,2.60]];
async function finish(){
  const r=run,A=ins.slice(-2),N=[...new Set([...A.map(p=>p.e.id),...[...G.saved].reverse()])],n=N.length,NS=G.shk.filter(x=>x.ok&&!N.includes(x.id)).map(x=>x.id),NK=[...N,...NS],L=[],FU=FN.fitorja(),iS=NK.indexOf('strategi'),me2=iS>=0&&meFemije(),nk=NK.length+(me2&&FU.k!='infekt'?2:0);/* me Strategin dalin edhe dy fëmijët e vet; kur dikush në grup ndryshon, ata kanë shkuar para */let q=Promise.resolve(),fz=1;W.ride=1;S.loop('lift',.6);S.muffle(1);cara();W.tI=15;
  await prov(()=>pas(W.theme('banesa'),r),r);me??=await prov(()=>make('ti',{},r),r);
  // figurat ngarkohen njëra pas tjetrës derisa të tjerët dalin; kush nuk arrin me ardhë (interneti) nuk e ndal fundin
  const mer=i=>{const p=q.then(()=>human(hyrja(NK[i]),r,1)).then(p=>L[i]=p,x=>{chk(r);console.warn(x);return null});q=p.catch(()=>{});return p},F=[],K=NK.map((_,i)=>i),merTh=()=>{const p=q.then(()=>merrFemijet(r,1)).catch(x=>{chk(r);console.warn(x);return[]});q=p.catch(()=>{});return p};let TH=me2&&iS<2?merTh():null;for(const i of[...K.slice(2,6),...K.slice(0,2),...K.slice(6)]){F[i]=mer(i);if(me2&&i==iS)TH??=merTh()}
  const PJ_=(FU.k=='pas'?FU.J.slice(0,Q.low?2:3):[]).map(id=>{const p=q.then(()=>human({k:'M',id,sg:['sy','vena']},r,1)).catch(x=>{chk(r);console.warn(x);return null});q=p.catch(()=>{});return p});
  let sa=12;const prit=async p=>{const t=W.t,v=await Promise.race([p,sleep(Math.max(.1,sa)).then(()=>0)]);sa-=W.t-t;chk(r);return v}; // krejt pritjet bashkë: më së shumti 12 sekonda
  await sleep(1.2);await until(()=>W.ud!=1);G.floor=0;W.show(0,'v');hud();W.kI=1.25;W.kc=['#ffe2b0','#ffd79a'];W.hallT=1.6;W.dalja(1);await until(()=>W.mberrij());await sleep(.35);W.ride=0;W.tI=30;W.show(0);S.loop('lift',0);S.play('ding');S.loop('dawn',.5,2);S.loop('room',0,2);S.loop('boil',0,1);await sleep(.6);S.muffle(0);if(n)await talk(null,'end1',{gap:0});await doors(0,1.6);W.dawnT=0;
  const hije=(p,v)=>{for(const k in p.mesh)if(k!='opacity2')p.mesh[k].castShadow=v},larg=V(0,1.5,-14),del=async(p,i)=>{const P=p.root.position;if(i>=A.length){P.set((i%2?.5:-.5),0,KZ+.42);p.root.rotation.y=Math.PI;p.root.visible=true;p.setEnv(W.env0,.9);dalin.add(p)}const s=P.x>0?1:-1;p.look=larg;p.lookW=.7;p.face={smile:.5,browUp:.2};
    const v=p.fe?1.3:1;await walk(p,s*.27,.12,'fast',v);if(fz>1)return;p.setEnv(null,1);const w=walk(p,s*rnd(.2,.42),-13.4,'fast',v);until(()=>P.z<-3.4||fz>1).then(()=>fz>1||hije(p,false)).catch(()=>{});await w;if(fz<2){p.root.visible=false;if(p!==L[i]&&L[i]){ins=ins.filter(q=>q!==p);p.dispose()}}}; // dy të parët kanë figurën e plotë: kur zhduken në dritë, i zë vendin figura e lehtë
  for(let i=0;i<n;i++){const p=A[i]||await prit(F[i]);if(!p)continue;del(p,i).catch(()=>{});tip(emriF(N[i])+' doli. '+(i+1)+' nga '+n,2.4);if(me2&&i==iS)for(const[j,k]of(await prit(TH)||[]).entries()){await sleep(.45);del(k,100+j).catch(()=>{})}await sleep(1.15)}
  // i fundit del lojtari: ecën kah drita
  let v=0,h=0,k=0;await until(dt=>{v=Math.min(1.5,v+dt*1.5);W.pos.z-=v*dt;h+=v*dt;W.pos.y=1.63-.024*Math.abs(Math.sin(h/.72*Math.PI));if(h/.72>k+1){k++;S.var('st',6,{g:.34,k:1,r:rnd(.92,1.08)})}W.dawnT=cl((-2.4-W.pos.z)/3.1,0,1);return W.dawnT>=1});if(NS.length)tip(lidh(NS.map(emriF))+(NS.length>1?' arritën':' arriti')+' nga shkallët.',4);await prit(Promise.all(F));fz=2;const PJ=(await prit(Promise.all(PJ_))||[]).filter(Boolean);await sleep(.15);
  // te dera e jashtme, krejt bashkë në dritën e mëngjesit
  const B=NK.map((_,i)=>L[i]||A[i]).filter(p=>p&&!p.gone),z0=-8.75,ST=B.find(p=>p.e.id=='strategi'),TF=ST&&nk>NK.length?await prit(TH)||[]:[];if(!TF.length)TH?.then(L=>L.forEach(k=>k.gone||k.dispose())).catch(()=>{});for(const p of A)if(!B.includes(p))p.dispose();ins=[];$('hud').hidden=true;$('tip').classList.remove('on');
  /* në ekran të shtrirë grupi rri djathtas, që teksti i fundit të mos i mbulojë fytyrat */pamF=()=>{const q=innerWidth/innerHeight,y=q<1,gj=q>2;W.pos.set(0,2.3,z0-(y?nk<3?2.3:nk<5?2.55:3.2:nk<5?2.0:gj?2.6:3.0));W.yaw=W.yawS=Math.PI+(y?0:cl(Math.atan(.355*q)-(nk<5?.25:gj?.375:.33),0,.3));W.pitch=W.pitS=-.36;W.zoom=W.zs=y?0:.5;W.tI=y?46:40};pamF();W.dy=-.2;W.torchOn=1;W.torch.angle=.72;W.torch.color.set('#ffdcb0');W.calm=1;W.flick=0;W.powerT=.8;W.door=0;W.gap=0;
  const vet=p=>p.root.traverse(o=>o.layers.set(2)),lart=p=>{p.root.visible=true;p.root.position.set(0,0,-30);p.play('idle',0);p.update(.016,W.c.position);return p.b.Head.getWorldPosition(V(0,0,0)).y},para=(p,x,z,s,d=1.5,v=1.05,ec='walk')=>{if(p.fe)ec=ec=='walk'?'fast':'run';const a=Math.atan2(-x,W.pos.z-z)+s;p.mv=(p.mv||0)+1;p.halt=false;p.look=null;p.lookW=.9;p.setEnv(null,1.15);p.root.position.set(x,0,z+d);p.root.rotation.y=a;const c=p.clip(ec),w=c.v*(p.leg*100/c.leg);p.play('idle',0);walk(p,x,z,ec,v/w,a,v).then(()=>p.play('idle',.45)).catch(()=>{})};
  /* fëmijët para, babai menjëherë pas tyre; të tjerët sipas gjatësisë */const RF=B.map(p=>[lart(p),p]).sort((a,b)=>a[0]-b[0]).map(x=>x[1]),tS=rnd(.4,1);if(TF.length){TF.forEach(lart);RF.splice(RF.indexOf(ST),1);RF.unshift(...TF,ST)}const fam=p=>p==ST||p.fe,vone=p=>NS.includes(p.fe?'strategi':p.e.id);
  RF.forEach((p,i)=>{const g=nk<3?1.24:1,[x,z]=VF[i];dalin.add(p);p.qete=i%3>0;hije(p,i<6);vet(p);p.face={smile:rnd(1,1.35),squint:rnd(.15,.35),browUp:rnd(.05,.25)};if(vone(p)){p.root.visible=false;/* ata nga shkallët arrijnë pak më vonë, me vrap */sleep(TF.length&&fam(p)?tS:rnd(.4,1.5)).then(()=>{p.root.visible=true;para(p,x*g,z0+z,rnd(-.1,.1),3.3,1.95,'fast')}).catch(()=>{})}else para(p,x*g,z0+z,rnd(-.1,.1))});
  show(me);vet(me);me.face={smile:.3};para(me,0,z0,0);let t=0;until(dt=>{t+=dt;W.dawnT=cl(1-t/1.5,0,1);return t>1.6}).catch(()=>{});await sleep(2.3);me.face={smile:1.2,squint:.25,browUp:.1};await FN.skena(FU,{r,me,grup:[...B,...TF],PJ,mes:W.yaw-Math.PI});G.on=false;if(!G.dita)putCP(null);over(true,FU.why,FU.k)}
let pamF=null; // kamera e pamjes së fundit; llogaritet prapë kur kthehet telefoni
const show=p=>{p.root.visible=true;p.root.traverse(o=>o.layers.set(0))};
function over(win,why,kod,vr){const A=G.shk.filter(x=>x.ok).map(x=>x.id),J=G.shk.filter(x=>!x.ok).map(x=>x.id),KF=win?G.saved.filter(id=>G.inf[id]):[],SV=G.saved.filter(id=>!KF.includes(id)),n=SV.length+A.length;if(win&&(!best||n>best.n||!best.w)){best={n:Math.max(n,best?.n||0),w:true};save()}
  const fk=FUND[kod]?kod:win?'mire':'hyri';$('et').textContent=FUND[fk][0];$('ew').textContent=win?why:'Kati '+G.floor+'. '+why;$('es').textContent=win?n:G.saved.length;$('esl').textContent=win?'të shpëtuar':'në lift';$('el').textContent=G.lost;$('ek').textContent=G.killed;
  $('names').replaceChildren(...[...(win?[['Dolën me lift',SV],['Arritën nga shkallët',A],['Nuk arritën nga shkallët',J],['Dolën të kafshuar',KF]]:[['Në lift ishin',G.saved]]),['Të kafshuar që i nxore',G.nxj]].filter(x=>x[1].length).map(([t,L])=>{const q=document.createElement('span');q.textContent=t+': '+L.map(win?emriF:emri).join(', ')+'.';return q}));$('again').hidden=win||!G.cp||G.cp.i==0||!!ve().pa||!!G.dita;FN.mbaro(win,fk,{n,A});if(!$('again').hidden)$('again').textContent='Vazhdo nga kati '+(N0-G.cp.i);$('end').hidden=false;$('fade').classList.remove('on');$('end').classList.toggle('win',win);if(!win){S.loop('room',.14);W.powerT=.1;W.hallT=.5;W.flick=.22;W.torchOn=0;const r=run,q=vr||{id:'z3'},B=Z[q.id];(async()=>{const p=await(B?beast({k:'B',id:q.id},r):human({k:'M',id:q.id,sg:['sy','vena']},r));/* mbi lojtarin rri ai që e zuri */if(r!==run){p.dispose();return}cur=p;p.dead=1;p.halt=true;if(!B)p.inf.uTurn.value=1;if(q.id!='z7')p.face={...DEADF};pamF=FN.rrezik(p,fk);pamF()})().catch(()=>{})}}
// ---------- vështirësia: zgjidhet në meny dhe vlen për lojën e re
function vsh(){const v=veshtirsia();$('vsn').textContent=VE[v].n;for(const b of document.querySelectorAll('[data-v]')){const x=b.dataset.v;b.setAttribute('aria-pressed',x==v)}}
for(const b of document.querySelectorAll('button[data-v]'))b.onclick=()=>{veshtirsia(b.dataset.v);vsh();$('vsd').close()};$('vsh').onclick=()=>{vsh();$('vsd').showModal()};$('vsx').onclick=()=>$('vsd').close();
// ---------- ekrani i parë: ai në lift
let mk=0;
async function menu(){const r=++run;mk=0;G.on=false;S.hush();clearAll();gjalle(0);zgjuar(0);setTimeout(()=>window.verCheck?.(),1500);$('hud').hidden=true;$('end').hidden=true;$('menu').hidden=false;$('best').textContent=best?'Rekordi yt: '+best.n+' nga '+NP+' të shpëtuar.':'';W.show(N0);W.door=0;const L=innerWidth>innerHeight*1.15;W.pos.set(L?.42:0,1.5,L?-1.75:-1.62);W.yaw=W.yawS=Math.PI;W.pitch=W.pitS=L?-.03:-.23;W.torchOn=0;W.hallT=.55;W.flick=.10;W.ex=1.6;W.pl[2].position.set(.35,2.0,-.35);
  try{await W.theme('banesa');me=me||await make('ti',{},r);if(r!==run)return;show(me);me.setEnv(W.env0,1.1);me.root.position.set(0,0,.36);me.root.rotation.y=Math.PI;me.look=null;me.lookW=.9;me.face={frown:.08,browDown:.12};me.play('idle',0)}catch(e){if(e instanceof Stop)return;console.error(e);window.ldG=1;$('ld').hidden=false;$('ld').textContent='Interneti u ndërpre. Po provoj prapë…';setTimeout(()=>r===run&&menu(),2500);return}
  window.ldG=0;clearInterval(ldI);const c=getCP();$('cont').hidden=!c;const nb=(b,a,k)=>b.innerHTML=`<span>${a}</span> <span>${k}</span>`;vsh();if(c)nb($('cont'),'Vazhdo','Kati '+(N0-c.i));$('go').className=c?'dy':'';nb($('go'),c?'Fillo nga e para':'Nise liftin','Kati '+N0);$('ld').hidden=true;$('go').hidden=false;FN.meny();$('fade').classList.remove('on')}
// ---------- cikli
function tick(n){requestAnimationFrame(tick);if(n-last<10.5&&n>=last)return;/* ekranet 120 Hz: 60 kuadro mjaftojnë, telefoni nxehet më pak */frame(cl((n-last)/1000||.016,.001,.05));last=n}
let slow=0,fc=0,ng=0,ngr=0; // ng: sa ngarkime janë në punë; ngr: sa herë është rikthyer pamja
// pauza: ndalet loja dhe zëri; hapet vetë kur del nga loja (thirrje, mesazh)
let ndal=false;function ngri(v){ndal=v;held=false;zgjuar(!v&&G.on);if(v)S.c?.suspend();else{if(!document.hidden)S.c?.resume();last=performance.now()}}
const pauz=v=>{if(v==ndal||v&&(!G.on||$('hud').hidden))return;if(v){$('pap').textContent=G.dita?'Loja e ditës nuk ruhet. Nëse del, fillon prej fillimit.':ve().pa?'Kjo lojë nuk ruhet.':'Loja ruhet çdo 4 kate.';$('pau').showModal()}else if($('pau').open)$('pau').close();ngri(v)};
function frame(dt){if(document.hidden||ndal)return;if(sub.t>0&&(sub.t-=dt)<=0)$('sub').classList.remove('on');if(tip.t>0&&(tip.t-=dt)<=0)$('tip').classList.remove('on');for(const f of[...movers])f(dt);W.mbuluar=!$('menu').hidden&&++mk>45;if(W.mbuluar)return;const c=W.c.position,mu=W.door>.975&&!W.broken?-.095-W.gap*.36:null;for(const p of cur?[cur,...shok]:shok)if(p.root.visible){p.muri=p.root.position.z<0?mu:null;p.update(dt,c)}for(const p of ins)if(p.root.visible)p.update(dt,p.look||c);for(const p of dalin)p.gone||p.update(dt,c);if(me&&me.root.visible)me.update(dt,c);
  if(cur&&cur.root.visible&&W.torchOn){cur.b.Head.getWorldPosition(hv);const d=hv.distanceTo(c);W.tD=d<1.7?1:d;W.ty+=((d<3.4?cl(Math.atan2(hv.y-.07-c.y,c.z-hv.z),-.5,.3):0)-W.ty)*Math.min(1,dt*4)}else{W.tD=1;W.ty*=1-Math.min(1,dt*4)}
  D?.hap(dt);TR?.hap(dt);FN?.tik(dt);W.frame(dt);
  if(!ng&&++fc>50){slow=slow*.95+dt*.05;if(slow<.019&&fc>1500&&W.pr<W.pr0&&ngr<2){ngr++;W.pr=Math.min(W.pr0,W.pr/.84);W.size();fc=0}else if(slow>.036&&fc>140&&W.pr>.75){W.pr=Math.max(.72,W.pr*.84);W.size();fc=0;slow=0;if(W.pr<.95&&W.torch.shadow.mapSize.x>512){W.torch.shadow.mapSize.set(512,512);W.torch.shadow.map?.dispose();W.torch.shadow.map=null}}}}
const hv=V(0,0,0),cvs=$('c'),aim=e=>W&&W.aim.set(e.clientX/innerWidth*2-1,1-(e.clientY-(D?.shtypur&&e.pointerType!='mouse'?64:0))/innerHeight*2);/* gjatë kontrollit drita bie pak mbi gisht, që gishti të mos e mbulojë */cvs.addEventListener('pointermove',e=>{if(e.pointerType=='mouse'||e.buttons||e.pressure)aim(e)});cvs.addEventListener('pointerdown',e=>{if(D?.p&&e.isPrimary!==false&&!e.button){D.shtyp(1);try{cvs.setPointerCapture(e.pointerId)}catch{}}KR?.prek(e.clientX,e.clientY);aim(e)});
for(const k of['ask','let','shut'])$(k).onclick=()=>act[k]&&act[k]();let held=false;$('push').addEventListener('pointerdown',e=>{e.preventDefault();held=true;act.push&&act.push()});for(const n of['pointerup','pointercancel','blur','keyup'])addEventListener(n,()=>{held=false;if(n!='keyup')D?.shtyp(0)});
addEventListener('keydown',e=>{if(e.repeat||ndal)return;const k=e.code;if(k=='KeyP')pauz(true);if(k=='KeyL')TR?.drita();if(!$('zgj').hidden){const b=[...$('zgj').querySelectorAll('button')],x=k=='Space'?b.find(q=>q.className=='kq'):/^Digit[1-9]$/.test(k)?b[k[5]-1]:null;if(x){e.preventDefault();x.click();return}}if(k=='Space'||k=='KeyF'){if(!$('push').hidden){e.preventDefault();held=true;act.push&&act.push()}else if(!$('shut').hidden&&!$('acts').hidden){e.preventDefault();$('shut').click()}}if(k=='KeyE'&&!$('let').disabled&&!$('acts').hidden&&!$('let').hidden)$('let').click();if(k=='KeyQ'&&!$('acts').hidden&&!$('ask').hidden)$('ask').click()});
// krejt ekrani kur nis loja; në iPhone kjo punon vetëm nga ikona në ekranin bazë
const alone=()=>navigator.standalone||matchMedia('(display-mode:fullscreen),(display-mode:standalone)').matches;
const full=()=>{const d=document,e=d.documentElement,f=e.requestFullscreen||e.webkitRequestFullscreen;if(!f||d.fullscreenElement||d.webkitFullscreenElement||navigator.standalone||matchMedia('(display-mode:fullscreen)').matches)return;try{f.call(e,{navigationUI:'hide'})?.catch?.(()=>{})}catch{}};
{const ua=navigator.userAgent,ios=/iPhone|iPad|iPod/.test(ua)||navigator.platform=='MacIntel'&&navigator.maxTouchPoints>1,and=/Android/.test(ua),app=/FBAN|FBAV|Instagram|TikTok|musical_ly|BytedanceWebview|Snapchat|; wv\)/i.test(ua),b=$('ins');
  window.instOn=()=>{b.hidden=alone()||self!==top||!(window.inst||ios||and)};instOn();addEventListener('appinstalled',()=>{window.inst=null;b.hidden=true});
  b.onclick=async()=>{const p=window.inst;if(p){window.inst=null;p.prompt();await p.userChoice.catch(()=>{});instOn();return}
    $('insw').hidden=!app;$('insb').textContent=ios?'Safari':'Chrome';$('insl').replaceChildren(...(ios?['Shtype butonin Share (katrori me shigjetë lart). Nëse s\'e sheh, shtype së pari ⋯','Zgjidhe “Add to Home Screen”','Shtype “Add”']:['Shtype menynë ⋮ lart djathtas','Zgjidhe “Add to Home screen” ose “Install app”','Shtype “Install”']).map(t=>{const l=document.createElement('li');l.textContent=t;return l}));$('insd').showModal()};$('insx').onclick=()=>$('insd').close()}
const begin=(at,dt)=>{full();S.init().catch(()=>{});start(at,'',dt)};$('go').onclick=()=>begin();$('again').onclick=()=>begin(1);$('cont').onclick=()=>{const c=getCP();if(c)G={cp:c};begin(c?1:0)};$('new').onclick=()=>begin();$('mny').onclick=()=>menu();$('test').onclick=()=>$('tst').showModal();$('tsx').onclick=()=>$('tst').close();for(const b of document.querySelectorAll('[data-t]'))b.onclick=()=>{$('tst').close();full();S.init().catch(()=>{});start(0,b.dataset.t)};const zeri=()=>{$('mute').querySelector('span').textContent=$('pmu').textContent=S.on?'Zëri: po':'Zëri: jo';$('mute').classList.toggle('jo',!S.on)};if(kuj(ls(),'lugatiZe')=='jo')S.on=false;zeri();for(const k of['mute','pmu'])$(k).onclick=()=>{kuj(ls(),'lugatiZe',S.mute()?null:'jo');zeri()};$('ps').onclick=()=>pauz(true);$('pvz').onclick=()=>pauz(false);$('pau').addEventListener('close',()=>pauz(false));$('lif').onclick=()=>hapFleten({t:G.saved.length?'Në lift, '+G.saved.length+' nga '+vend():'Lifti është i zbrazët',p:G.saved.length?'Zgjidhe dikë për ta nxjerrë ose shëruar.':'Këtu shfaqen ata që i lë brenda. Secili di të bëjë diçka.',bt:G.saved.length?[{k:'nxirr',kq:'kq',po:z=>z.length==1,t:z=>z.length&&G.nx.includes(z[0])?'Le të rrijë':'Nxirre në katin tjetër'},...(G.kuti>0?[{k:'ndihma',po:z=>z.length==1&&!G.sher.includes(z[0]),t:()=>'Ndihma e parë ('+G.kuti+')'}]:[])]:[]}).then(q=>{if(!q)return;const id=q.z[0];if(q.k=='ndihma'){G.ndih=id;tip('Ndihma e parë për '+emri(id)+' sapo të niset lifti.',4)}else if(G.nx.includes(id)){G.nx=G.nx.filter(x=>x!=id);tip(emri(id)+' rri në lift.',3)}else{G.nx.push(id);tip(emri(id)+' zbret në katin tjetër.',3.5)}}).catch(()=>{});$('pda').onclick=()=>{const m=G.on;G.on=false;pauz(false);if(m){S.hush();menu()}};addEventListener('resize',()=>{pamF?.();if(ndal)W.frame(0)});$('cr').onclick=()=>$('crd').showModal();$('crx').onclick=()=>$('crd').close();
cvs.addEventListener('webglcontextlost',e=>{e.preventDefault();++run;G.on=false;S.hush();$('hud').hidden=$('end').hidden=true;$('menu').hidden=false;$('go').hidden=$('cont').hidden=true;$('fade').classList.remove('on');$('ld').hidden=false;$('ld').textContent='Telefoni e ndali lojën. Rifresko faqen për të vazhduar.';if(!document.hidden&&performance.now()-duk>5000)lehteso();const n=+kuj(ss(),'lugatiGl')||0;kuj(ss(),'lugatiGl',n+1);if(n<2)setTimeout(()=>location.reload(),1500)});let duk=0;
addEventListener('contextmenu',e=>e.preventDefault());document.addEventListener('visibilitychange',()=>{if(!document.hidden)duk=performance.now();gjalle(G.on&&!document.hidden);if(!S.c)return;if(document.hidden){pauz(true);S.c.suspend()}else if(!ndal)S.c.resume()});addEventListener('pointerdown',()=>{if(S.c&&S.c.state!='running'&&!ndal&&!document.hidden)S.c.resume()},true);
(async()=>{const low=window.LOW??(Date.now()-(+kuj(ls(),'lugatiLehte')||0)<2592e5||(navigator.deviceMemory?navigator.deviceMemory<=3:(navigator.hardwareConcurrency||4)<=2));Q.low=low;try{W=new World(cvs,low);W.pr0=W.pr}catch(e){console.error(e);clearInterval(ldI);$('ld').textContent='Ky telefon ose shfletues nuk e hap dot lojën 3D.';return}
  {const L={get W(){return W},S,sleep,until,walk,talk,tip,sub,zo,rnd,pick,cl,V,emri,ka,zgjidh,buzz,ve,pas,doors,figura,prapa,zeVendin,hud,hyrja,zbret,shkP,largo,kill,dalin,btn,beast,humb,assault,siege,breach,dem,cara,lejo,zbresin,hyn,vend,arrit,step,rasti,nisDiten:d=>begin(0,d),get act(){return act},get TR(){return TR},get BR(){return BR},get G(){return G},get ins(){return ins},get D(){return D},get cur(){return cur},set cur(v){cur=v}};D=drita(L);BR=brenda(L);TR=terri(L);JH=zeriPas(L);KR=korridori(L);FN=perfundimi(L)}
  for(;;)try{await loadAnims();await W.load();window.ldG=0;break}catch(e){console.error(e);window.ldG=1;await new Promise(k=>setTimeout(k,2500))}
  window.__g={W,S,frame,get G(){return G},get cur(){return cur},get ins(){return ins},get act(){return act},get me(){return me},get near(){return near},start,menu,H,Z,make,movers,human,over,get D(){return D},get BR(){return BR},get TR(){return TR},get JH(){return JH},get KR(){return KR},get FN(){return FN},beast};await menu();if(!window.__noraf)requestAnimationFrame(tick)})();
