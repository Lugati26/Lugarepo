// I kafshuari brenda liftit: së pari kollitet, pastaj dridhet, pastaj hesht dhe zbehet, dhe në fund kthehet. Lojtari vendos a e nxjerr, a e shëron, a e lë.
import {H} from './rregulla.js';
import {njolla} from './drita.js';
// si duket në secilën fazë: zbehja, venat, sytë
const PM=[[0,0,0],[.10,.05,0],[.30,.22,.10],[.62,.66,.34]];
export function brenda(L){
  const{W,S,sleep,until,walk,talk,tip,sub,zo,rnd,pick,cl,V,emri,ka,zgjidh,buzz}=L;
  // pamja sipas fazës; thirret edhe kur figura e dikujt krijohet prapë
  const pamja=(p,st)=>{const u=p.inf?.uInf?.value,m=PM[Math.min(3,st||0)];if(!u||!p.mesh.head)return;u.x=m[0];u.y=m[1];u.w=m[2];p.twitch=st>=2?.8:0;p.pant=st>=3?1:p.pant;if(st>=3){p.face={jaw:.05,browDown:.15,frown:.3};p.blinks=.3}};
  // kolla: trupi përkulet dhe dora shkon te goja
  function kollitu(id,p){const f=H[id][1],x=p?cl(p.root.position.x*1.1,-.7,.7):pick([-.6,.6]);S.kolla(f,{g:p?1.1:.75,p:x,r:(f?1.04:.96)*rnd(.96,1.05)});if(!p)return sleep(1.3);
    const i=Math.random()<.5?0:1,F0=p.face,q=V();let t=0;p.face={...F0,jaw:.38,squint:.6,browDown:.55};return until(dt=>{t+=dt;const g=cl(t/.22,0,1)*cl((1.75-t)/.4,0,1);let b=0;for(const s of[.06,.42,.80])b+=Math.exp(-Math.pow((t-s-.05)/.085,2));p.lean=.20*b+.05*g;p.b.Head.getWorldPosition(q);const a=p.root.rotation.y;q.x+=Math.sin(a)*.13;q.z+=Math.cos(a)*.13;q.y+=.0;p.reach[i]=.94*g*g*(3-2*g);p.rt[i].copy(q);if(t>1.2&&p.face!==F0)p.face=F0;return t>1.8||p.gone}).then(()=>{p.reach[i]=0;p.lean=0})}
  // del përpara, mes lojtarit dhe derës, që të shihet mirë
  async function para(id,r){let p=L.ins.find(q=>q.e.id==id);const fsh=!p;if(fsh){p=await L.figura(id,r);p.look=null}else{W.yaw=p.root.position.x>0?-.62:.62;W.tI=7}return{p,fsh}}
  async function kthehu(p,fsh){p.look=null;const s=p.vs||1;if(fsh){L.prapa(p);return}await L.zeVendin(p,s);p.look=V(0,1.6,1.3)}
  // dikush u kollit ose po ndryshon: lojtari e sheh, e kontrollon me dritë dhe vendos
  async function dyshim(id,st,r){
    const G=L.G,I=G.inf[id];S.pre(id,2);S.pre('ti',2);const{p,fsh}=await para(id,r);p.vs=p.root.position.x>0?1:-1;if(I)pamja(p,st);
    if(!fsh)await sleep(.35);if(st<3)kollitu(id,p).catch(()=>{});await sleep(fsh?.1:.8);talk(null,st<3?'kl1':'kl2',{gap:0}).catch(()=>{});
    if(p.tel)p.tel(0);await walk(p,0,.10,'walk',1,0);W.yaw=0;W.tI=9;p.play(st==3?'idle':pick(['nerv','nerv2']),.4);
    if(st<3){await sleep(.3);talk(p,'kl',{clip:null}).catch(()=>{})}else{sub(emri(id),'…',2.4);zo(p,'bz',{g:.55});S.play('hb',{g:.7})}
    if(ka('linda')&&id!='linda'&&I){I.di=1;tip('Linda: '+emri(id)+' po ndryshon!',4)}else if(!G.kshL){G.kshL=1;tip('Mbaje shtypur mbi trup dhe kontrolloje me dritë.',5)}
    L.D.nis(p,1.32);const k=await zgjidh([['nxirr','Nxirre në katin tjetër',1],G.kuti>0&&['ndihma','Ndihma e parë ('+G.kuti+')'],['lere','Lëre']],st<3?17:14,'lere',dt=>{if(st==3&&Math.random()<dt*.35)zo(p,'bz',{g:.5})});const pa=L.D.gjet;L.D.ndal();if(I&&pa)I.di=1;
    if(k=='nxirr'){if(!G.nx.includes(id))G.nx.push(id);talk(null,pick(['nx1','nx2']),{gap:0}).catch(()=>{});p.face={browUp:.8,frown:.6};tip(emri(id)+' zbret në katin tjetër.',3);await sleep(.8)}
    else if(k=='ndihma')await sheroj(id,p,r);
    await kthehu(p,fsh);W.tI=15}
  // ndihma e parë: plaga pastrohet dhe lidhet; te dikush i shëndoshë shkon kot
  async function sheroj(id,p,r){const G=L.G,I=G.inf[id];G.kuti--;L.hud();await talk(null,'nd1',{gap:.1});S.play('sm2',{g:.8});if(!I){await talk(p,'kl',{gap:0});tip('Nuk kishte kafshim. Ndihma e parë shkoi kot.',4);return}
    if((I.st||0)<3)await talk(p,'rf',{gap:.1});sheruar(id,p);(G.fal??=[]).push(id);L.arrit('mjeku');let t=0;const u=p.inf.uInf.value,a=[u.x,u.y,u.w];until(dt=>{t+=dt;const k=1-cl(t/1.6,0,1);u.x=a[0]*k;u.y=a[1]*k;u.w=a[2]*k;return t>1.6}).catch(()=>{});p.twitch=0;p.pant=0;p.face={browUp:.4,smile:.35};await sleep(.5);await talk(p,'fm',{gap:.2});tip(emri(id)+' u shërua.',3.5)}
  function sheruar(id,p){const G=L.G,e=L.hyrja(id),I=G.inf[id];delete G.inf[id];e.sh=1;(G.sher??=[]).push(id);G.nx=G.nx.filter(x=>x!=id);if(I)G.h=G.h.slice(0,I.i0)+'1'+G.h.slice(I.i0+1);if(p?.nj)njolla(p,e.vk,e.an,'fashe')}
  // kthehet në zombi: drita fiket dhe del para lojtarit
  async function kthehet(id,r){let p=L.ins.find(q=>q.e.id==id);if(p)L.ins.splice(L.ins.indexOf(p),1),L.dalin.add(p);S.play('fa1',{g:.6});if(!p)p=await L.figura(id,r);pamja(p,3);const x=p.root.position.x;kollitu(id,p).catch(()=>{});await sleep(1.1);W.yaw=x>0?-.55:.55;W.tI=7;await sleep(.9);zo(p,'gz',{g:.9});p.halt=true;p.twitch=3;p.face={jaw:.6,browDown:.8,wide:.4};await sleep(.8);L.D.ndal();
    S.play('snap');W.powerT=0;W.torchOn=0;W.ride=0;S.loop('lift',0,.3);S.loop('buzz',0,.1);W.yaw=0;await sleep(1.0);S.play('hb',{g:1});zo(p,'bz',{k:0,g:1.2});await sleep(1.0);p.dead=1;p.inf.uTurn.value=1;p.reach=[0,0];p.lean=0;p.root.position.set(0,0,.15);p.root.rotation.y=0;L.dalin.delete(p);L.cur=p;
    await L.kill(p,emri(id)+' e kishte fshehur kafshimin.','lifti')}
  // thirret në çdo zbritje, para katit e
  async function rruga(e,r){const G=L.G,I=G.inf;for(const id in I)if(!ka(id))delete I[id];
    if(G.ndih){const id=G.ndih;G.ndih=null;if(ka(id)&&G.kuti>0){S.pre(id,2);S.pre('ti',2);await sleep(.5);const{p,fsh}=await para(id,r);p.vs=p.root.position.x>0?1:-1;await walk(p,0,.10,'walk',1,0);W.yaw=0;W.tI=9;p.play('idle',.4);await sheroj(id,p,r);await kthehu(p,fsh);W.tI=15;return 1}}
    if(ka('mjeku')){const id=Object.keys(I).find(x=>x!='mjeku'&&G.i-I[x].i0>=1);if(id){S.pre(id,2);await sleep(.7);S.play('sm1',{g:.6});const p=L.ins.find(q=>q.e.id==id);sheruar(id,p);if(p)pamja(p,0);tip('Dr. Iliri gjeti një kafshim te '+emri(id)+' dhe e pastroi.',5);await sleep(.9);const l=await L.pas(S.say(id,'fm',{g:.8}),r);if(l){sub(emri(id),l.t,l.d+.6);p?.say(l);await sleep(l.d+.3)}return 1}}
    let ev=null;for(const id in I){const q=I[id];if(G.nx.includes(id))continue;const st=Math.min(4,Math.floor((G.i-q.i0)*L.ve().hap+.001));if(st>(q.st||0)&&(!ev||st>ev.st))ev={id,st}}
    if(ev){I[ev.id].st=ev.st;if(ev.st==4){await kthehet(ev.id,r);return 1}for(const p of L.ins)if(p.e.id==ev.id)pamja(p,ev.st)}
    else if(e.kl&&!G.test){const A=G.saved.filter(id=>!I[id]&&!G.nx.includes(id)&&S.line(id,'kl'));if(A.length)ev={id:A[(G.i*7+3)%A.length],st:e.kl}}
    if(!ev)return 0;if(ev.st>1){await sleep(.5);await dyshim(ev.id,ev.st,r);return 1}
    // herën e parë vetëm dëgjohet
    S.pre(ev.id,2);S.pre('ti',2);await sleep(.6);const p=L.ins.find(q=>q.e.id==ev.id);kollitu(ev.id,p).catch(()=>{});await sleep(.7);tip(ka('linda')&&I[ev.id]&&ev.id!='linda'?'Linda: '+emri(ev.id)+' po ndryshon!':'Dikush në lift u kollit.',4);if(ka('linda')&&I[ev.id])I[ev.id].di=1;
    const k=await zgjidh([['pyet','Kush u kollit?'],['lere','Lëre']],6,'lere');if(k=='pyet')await dyshim(ev.id,1,r);return 1}
  // në kat dalin ata që i nxori lojtari
  async function nxirri(r){const G=L.G,N=G.nx.filter(ka);if(!N.length){G.nx=[];return}W.flick=.03;await L.doors(0);for(const id of N){const Q=L.figura(id,r);Q.catch(()=>{});const p=await Q;W.yaw=p.root.position.x>0?-.45:.45;W.tI=9;await sleep(.5);W.yaw=0;W.tI=22;const keq=(G.inf[id]?.st||0)>2,t=L.largo(id);await L.zbret(id,r,Q,keq);tip(t||emri(id)+' nuk ishte i kafshuar. Po zbret nga shkallët.',4.5)}await sleep(1.4)}
  return{rruga,nxirri,pamja,sheroj,sheruar,kollitu}}
