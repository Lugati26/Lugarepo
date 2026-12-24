// Rrjedha e lojës
{
const $=i=>document.getElementById(i),T=THREE,rnd=(a,b)=>a+Math.random()*(b-a),pick=a=>a[Math.random()*a.length|0],shuf=a=>a.map(x=>[Math.random(),x]).sort((p,q)=>p[0]-q[0]).map(x=>x[1]);
const H={
 puntori:{n:'Besimi',p:110,hi:'Jam Besimi, mirëmbajtësi. Ma hap rrugën, shpejt!',a:['Besimi. Unë i ndreqi dyert këtu.','U fik gjeneratori. Pastaj dëgjova gërvishtje në mure.'],ty:'Ta ndreq pak derën. Kam veglat me vete.'},
 biznesi:{n:'Arditi',p:120,hi:'Faleminderit Zotit, punon! Më lër të hyj.',a:['Arditi, nga zyra 14. Kam ngelur vonë në punë.','Kolegu im doli në korridor dhe nuk u kthye.'],ty:'Mos ndalo më. Të lutem, mos ndalo.'},
 plaku:{n:'Xha Rexhepi',p:95,hi:'Bir, a ka vend edhe për mua?',a:['Rexhepi. Dyzet vjet jetoj në këtë kat.','Fqinji trokiti. Po fqinji im ka vdekur në vjeshtë.'],ty:'Zoti të ruajtë, bir.'},
 plaka:{n:'Nana Hyrë',p:210,hi:'Prit, prit… më dhembin këmbët.',a:['Hyrja, bir. Ta kam sjellë bukën mijëra herë.','Diçka ecte në tavan. Me duar.'],ty:'Shikoji sytë, bir. Ata s’dinë t’i bëjnë sytë.'},
 studenti:{n:'Liridoni',p:135,hi:'Hej! Hej! Mos e mbyll!',a:['Liridoni, banoj te shokët.','Shoku im po qeshte. Nuk pushonte së qeshuri.'],ty:'Njeri normal nuk qesh ashtu…'},
 vrapuesja:{n:'Vesa',p:230,hi:'Kam vrapuar gjashtë kate. Hap!',a:['Vesa. Isha në palestër lart.','Shkallët janë plot me ta. Mos dil në shkallë.'],ty:'Ata vrapojnë më shpejt se unë.'},
 gruaja:{n:'Drita',p:215,hi:'A je njeri? Më thuaj që je njeri.',a:['Drita, nga apartamenti 7.','Burri im u kthye në shtëpi dy herë brenda natës.'],ty:'Po e pe dikë dy herë, mbylle derën.'},
 roja:{n:'Agroni',p:90,hi:'Roja i natës. Jam vetëm.',a:['Agroni, rojë këtu prej tri vitesh.','Kamerat tregonin njerëz pa hije. Pastaj u fikën.'],ty:'Kur të godasin, shtyje derën fiks në goditje.'},
 infermierja:{n:'Sara',p:225,hi:'Jam infermiere. Nuk jam e lënduar.',a:['Sara. Punoj te klinika në këtë kat.','Pacienti pa puls u ngrit në këmbë.'],ty:'Nuk marrin frymë dhe nuk mbyllin sytë. Shikoji mirë.'},
 shefi:{n:'Fatmiri',p:100,hi:'Oh… shkallët… nuk mundem më.',a:['Fatmiri. Kam furrën poshtë.','Pashë një duar… deri te gjunjët, more.'],ty:'Te furra ime, bukë falas për ty gjithmonë.'},
 mjeku:{n:'Dr. Kenji',p:125,hi:'Mjek. Të lutem, më lër brenda.',a:['Doktor Kenji. Jam për vizitë këtu.','Ata imitojnë. Çdo herë pak më mirë.'],ty:'Trupi i tyre bën gabime: qafa, krahët, goja.'},
 vajza:{n:'Mira',p:240,hi:'Shhh. Janë afër. A mundem të hyj?',a:['Mira, studente. Njëzet e dy vjeç.','U fsheha në dollap një orë. Diçka merrte erë te dera.'],ty:'Të dëgjojnë. Edhe tani.'}};
const SIGN={
 zi:{o:{eyes:'black'},w:'Sytë ishin krejt të zinj.'},
 qesh:{o:{grin:1,noBlink:1},w:'Qeshja ishte shumë e gjerë dhe nuk lëvizte.'},
 krah:{o:{arm:1.42,claw:.6},w:'Krahët i arrinin deri te gjunjët.'},
 qafe:{o:{tilt:1.12,noBlink:1},w:'Qafa ishte e thyer anash.'},
 dridh:{o:{twitch:1,noBlink:1,skin:'#b9bfb4'},w:'Koka dridhej dhe lëkura ishte e hirtë.'},
 bardh:{o:{eyes:'white',still:1},w:'Sytë ishin të bardhë, pa bebe.'},
 ngrir:{o:{still:1,noBlink:1,grin:.5,skin:'#c3c8bd'},w:'Nuk merrte frymë dhe nuk i mbyllte sytë.'}};
const LIE=[['Kush… je… ti?','Hap. Hap. Hap.'],['Jam njeri. Jam shumë njeri.','Ftohtë këtu jashtë. Ngrohtë brenda teje.'],['Emri im është… emri im.','Nuk ndodhi asgjë. Asgjë nuk ndodh kurrë.'],['Unë banoj këtu. Ne banojmë këtu.','Sa veta keni brenda? Numëroji për mua.']];
const BEAST={
 gjatoshi:{n:'Gjatoshi',o:{arm:1.3,leg:1.06,neck:1.5,claw:1,hunch:.2,fangs:1.5,rough:.36,eyes:'white',scale:.86,pace:4.6},v:3.6,p:.8,hits:4},
 zvarraniku:{n:'Zvarraniku',o:{arm:1.1,claw:1,eyes:'black',fangs:1,pace:15},v:5.2,p:1.7,hits:4,crawl:1},
 kasapi:{n:'Kasapi',o:{wide:1.08,scale:.94,eyes:'white',fangs:1.3,claw:1,pace:7},v:3.3,p:.55,hits:5}};
const PLAN='HmHBhmHMbHmHMHbHmHMB'.split(''),THEMES=['banesa','spital','zyra','bodrum'];
let W,G={},run=0,cur=null,ins=[],act={},best=null,near=0,last=performance.now(),movers=new Set(),down=false;
try{best=JSON.parse(localStorage.getItem('zbritja')||'null')}catch{}
const save=()=>{try{localStorage.setItem('zbritja',JSON.stringify(best))}catch{}};
class Stop extends Error{}
const sleep=(s,r=run)=>new Promise((ok,no)=>{let t=0;movers.add(function f(dt){if(r!==run){movers.delete(f);no(new Stop);return}t+=dt;if(t>=s){movers.delete(f);ok()}})});
const until=(fn,r=run)=>new Promise((ok,no)=>{movers.add(function f(dt){if(r!==run){movers.delete(f);no(new Stop);return}const v=fn(dt);if(v){movers.delete(f);ok(v)}})});
function say(who,txt,s=3.4){$('sub').innerHTML='';if(who){const b=document.createElement('b');b.textContent=who;$('sub').append(b)}$('sub').append(txt);$('sub').classList.add('on');clearTimeout(say.t);say.t=setTimeout(()=>$('sub').classList.remove('on'),s*1000)}
function hud(){$('kat').textContent=G.floor??'';$('shp').textContent=G.saved.length;const h=Math.max(0,G.hp);$('hpb').style.width=h+'%';$('hpb').classList.toggle('low',h<40);$('hpt').textContent=Math.round(h)+'%'}
function btn(m){for(const k of['ask','let','shut'])$(k).hidden=!m.includes(k);$('acts').hidden=!m.length}
async function move(p,x,z,v,face){const P=p.root.position,id=p.mv=(p.mv||0)+1;await until(dt=>{if(id!=p.mv)return 1;const dx=x-P.x,dz=z-P.z,d=Math.hypot(dx,dz);if(d<.03||p.halt){p.walk*=.6;p.walk<.05&&(p.walk=0);return p.walk==0||p.halt}
  const s=Math.min(d,v*dt);P.x+=dx/d*s;P.z+=dz/d*s;p.walk+=(Math.min(1,v/1.3)-p.walk)*Math.min(1,dt*8);const a=Math.atan2(dx,dz);let q=a-p.root.rotation.y;q=Math.atan2(Math.sin(q),Math.cos(q));p.root.rotation.y+=q*Math.min(1,dt*9);
  p.st=(p.st||0)+s;if(p.st>.72){p.st=0;Snd.step(.05+.18/(1+Math.abs(P.z-1.7)))}});if(face!=null&&id==p.mv)await turn(p,face)}
const turn=(p,a)=>until(dt=>{let q=a-p.root.rotation.y;q=Math.atan2(Math.sin(q),Math.cos(q));p.root.rotation.y+=q*Math.min(1,dt*7);return Math.abs(q)<.04});
async function doors(to,s=.85){Snd.door();const a=W.door;let t=0;await until(dt=>{t+=dt/s;W.door=a+(to-a)*Math.min(1,t)*Math.min(1,t)*(3-2*Math.min(1,t));return t>=1})}
function drop(){if(cur){cur.dispose();cur=null}}
function clearAll(){drop();ins.forEach(p=>p.dispose());ins=[];act={};near=0;btn([]);$('push').hidden=true;$('tip').classList.remove('on');W.broken=0;W.powerT=1;W.pitch=0;W.zoom=0;W.torchOn=1;W.scare=0;W.ride=false;W.push=0;W.yaw=0;document.body.classList.remove('hurt')}
function deck(){ // radha e ndalesave
  const hs=shuf(Object.keys(H)),sg=shuf(Object.keys(SIGN)).filter(x=>x!='ngrir'),bs=['zvarraniku','gjatoshi','zvarraniku','kasapi'];hs.splice(hs.indexOf('puntori'),1);hs.splice(5,0,'puntori');let i=0;
  return PLAN.map((c,n)=>c=='H'||c=='h'?{k:'H',id:hs[i++%12]}:c=='m'||c=='M'?{k:'M',id:pick(hs.slice(0,Math.max(3,i+3))),sg:n==1?'zi':n>=17?'ngrir':sg.splice(sg.findIndex(x=>x!='zi'),1)[0]||'zi'}:{k:'B',id:bs.shift()})}
async function make(e){const o=e.k=='B'?{...BEAST[e.id].o}:e.k=='M'?{...SIGN[e.sg].o,fangs:.8,hideFangs:1}:{};if(e.id=='roja'||e.id=='infermierja'||e.id=='vajza'||e.id=='mjeku')o.brow='#17110d';if(e.id=='plaku'||e.id=='plaka')o.brow='#8d8a84';const p=await Chars.make(e.id,o);p.e=e;if(e.k=='B'){p.pose=BEAST[e.id].crawl?'crawl':'stand';p.face.scream=.35}return p}
async function start(at){
  const r=++run;clearAll();const c=at&&G.cp?G.cp:null;
  G=c?{...c,hp:Math.max(60,c.hp),saved:[...c.saved],cp:c}:{i:0,saved:[],lost:0,hp:100,deck:deck(),killed:0};
  W.resetDoor();for(let k=100;k>G.hp+8;k-=14)W.dent(.5);W.door=1;$('menu').hidden=true;$('end').hidden=true;$('hud').hidden=false;G.floor=20-G.i;W.show(G.floor,'v');hud();G.on=true;
  try{for(;G.i<PLAN.length;G.i++){if(G.i%5==0)G.cp={...G,saved:[...G.saved],cp:null};await stop(r)}await finish()}catch(e){if(!(e instanceof Stop)){console.error(e);say('','Diçka nuk u ngarkua. Kontrollo internetin.',6);menu()}}
}
async function stop(r){
  const e=G.deck[G.i],fl=20-G.i;W.ride=true;W.yaw=0;Snd.hum(.16);W.gap=G.hp<50?(50-G.hp)/50*.1:0;
  const mk=make(e);mk.catch(()=>{});W.build(THEMES[(G.i/2|0)%4],fl);W.hallP=e.k=='B'?.45:1;
  if(G.i==0){say('','Je operatori i liftit të fundit. Zbrit në katin 0 dhe shpëto sa më shumë njerëz.',4.6);await sleep(3.6)}
  else if(ins.length&&!G.told){G.told=1;const q=ins[ins.length-1];W.yaw=q.root.position.x>0?-.62:.62;await sleep(.7);say(H[q.e.id].n,H[q.e.id].ty,3.6);Snd.talk(H[q.e.id].p);q.talk=1;await sleep(2.6);q.talk=0;W.yaw=0;
    if(q.e.id=='puntori'){G.hp=Math.min(100,G.hp+35);W.resetDoor();for(let k=100;k>G.hp+8;k-=14)W.dent(.4);W.gap=0;Snd.bang(.3);hud();tip('Besimi e ndreqi derën: +35%')}}
  else{if(Math.random()<.4)setTimeout(()=>r==run&&Snd.far(),900);await sleep(2)}
  G.floor=fl;W.show(fl,'v');hud();const p=cur=await mk;if(r!==run){p.dispose();throw new Stop}
  await sleep(.6);W.ride=false;Snd.hum(.05);Snd.ding();W.show(fl);W.shake=.35;
  p.root.position.set(rnd(-.25,.25),0,e.k=='B'?-9.5:-7.2);p.root.rotation.y=0;W.s.add(p.root);await sleep(.55);
  await doors(0);
  if(e.k=='B')await beast(p,e);else await caller(p,e);
  if(!G.on)throw new Stop;
  await sleep(.5);drop();
}
function tip(t){$('tip').textContent=t;$('tip').classList.add('on');clearTimeout(tip.t);tip.t=setTimeout(()=>$('tip').classList.remove('on'),5200)}
async function caller(p,e){
  const h=H[e.id],mon=e.k=='M';let asked=0,choice=null;
  act.shut=()=>choice='shut';act.let=()=>choice='let';act.ask=()=>{if(near&&asked<2){const l=mon?(e.lie||(e.lie=G.i>9&&Math.random()<.5?h.a:pick(LIE))):h.a;const q=['Kush je?','Çka ndodhi aty?'][asked];say('Ti',q,1.2);const k=asked++;$('ask').disabled=true;const r=run;setTimeout(()=>{if(r!=run||cur!=p)return;say('?',l[k],3.4);Snd.talk(mon?h.p*.8:h.p);p.talk=1;setTimeout(()=>{p.talk=0;$('ask').disabled=asked>1},1300)},1100)}};
  $('ask').disabled=false;$('let').disabled=true;near=0;btn(['ask','let','shut']);
  if(G.i==0)tip('Rrëshqit gishtin për ta drejtuar dritën');if(G.i==1)tip('Shikoje mirë fytyrën para se ta lësh brenda');
  p.halt=false;move(p,(Math.random()-.5)*.2,-.78,mon?1.05:1.35,0).then(()=>{if(choice||cur!=p)return;near=1;W.zoom=1;$('let').disabled=false;if(!mon||Math.random()<.7){say('?',h.hi,3.6);Snd.talk(mon?h.p*.85:h.p);p.talk=1;setTimeout(()=>p.talk=0,1500)}},()=>{});
  let t=0,lim=mon?rnd(17,23):30;const c=await until(dt=>{t+=dt;if(t>lim-5&&t<lim)W.hallP=Math.random()<.2?.1:.8;return choice||(t>lim&&'late')});const was=near;near=0;btn([]);p.halt=true;W.zoom=0;
  if(c=='let'){
    p.halt=false;const side=ins.length&&ins[ins.length-1].root.position.x>0?-1:1;const old=ins.find(q=>Math.sign(q.root.position.x)==side);if(old){old.dispose();ins.splice(ins.indexOf(old),1)}
    if(mon)p.lookOn=1;await move(p,side*.1,.15,1.25);await move(p,side*.62,.66,1.1,-side*.55+(mon?0:0));cur=null;
    if(!mon){p.root.traverse(o=>o.castShadow=false);ins.push(p);G.saved.push(e.id);G.told=0;Snd.tone;hud();await doors(1);Snd.hum(.16);return}
    cur=p;await doors(1);await inside(p,e);return;
  }
  if(c=='shut'){
    if(!mon){const lost=!0;say(h.n,pick(['Jo! Mos! Jam njeri!','Të lutem! Hap derën!','Prit! Ata po vijnë!']),2.6);p.reach=was?.55:0;p.face.scream=.45;await doors(1,.75);if(was){Snd.bang(.35);W.shake=.3;await sleep(.5);Snd.bang(.35);await sleep(.7)}G.lost++;tip(h.n+' ishte njeri. E humbe.');p.root.visible=false;setTimeout(()=>Snd.scream(),500);await sleep(1.4);return}
    if(Math.random()<.25&&G.i<8){await doors(1);tip('E kape! '+SIGN[e.sg].w);G.killed++;await sleep(1.2);return}
    await assault(p,1.9,3,SIGN[e.sg].w);return;
  }
  if(mon){reveal(p);await sleep(.35);await assault(p,3.4,3,SIGN[e.sg].w,true);return}
  // njeriu priti tepër gjatë
  W.hallP=0;Snd.snap();await sleep(.5);say(h.n,'JO—',1);Snd.scream();p.root.visible=false;await sleep(.5);G.lost++;tip('Vonove shumë. Errësira e mori '+h.n+'.');W.hallP=1;await doors(1,.7);await sleep(.8);
}
function reveal(p){p.o.still=0;p.o.tilt=0;p.o.pace=9;p.fm&&p.fm.forEach(m=>m.visible=true);p.o.fast=16;p.reach=1;Snd.scream();const t0=p.t;until(()=>{p.face.scream=Math.min(1.1,(p.t-t0)*4);p.face.grin*=.8;return p.face.scream>=1.1}).catch(()=>{})}
async function beast(p,e){
  const b=BEAST[e.id];let shut=0;act.shut=()=>shut=1;btn(['shut']);Snd.growl(.4,1.8,b.p);
  if(G.i<5)tip('Kjo nuk është njeri. MBYLLE DERËN!');
  if(e.id!='zvarraniku'){p.halt=false;move(p,0,-6.6,.8,0).catch(()=>{})}
  const w=rnd(1.5,3.1);let t=0;await until(dt=>(t+=dt)>w||shut);p.halt=true;btn([]);await assault(p,b.v,b.hits,b.n,!shut);
}
// kush arrin i pari: dera apo krijesa
async function assault(p,v,hits,why,wait){
  const b=p.e.k=='B'?BEAST[p.e.id]:{p:1};let shut=!wait;act.shut=()=>{if(!shut){shut=1;Snd.door()}};if(wait)btn(['shut']);else Snd.door();
  if(p.e.k=='M')reveal(p);else{p.face.scream=1;Snd.growl(.9,1.3,b.p);if(!b.crawl)p.reach=1}
  p.mv=(p.mv||0)+1;p.halt=false;p.walk=1;const P=p.root.position,crawl=p.pose=='crawl',edge=crawl?-.95:-.8;let jam=false;p.root.rotation.y=0;
  await until(dt=>{P.z=Math.min(edge,P.z+v*dt);P.x*=1-dt*2;p.walk=1;p.st=(p.st||0)+v*dt;if(p.st>.6){p.st=0;Snd.step(.3)}if(shut)W.door=Math.min(1,W.door+dt/.85);if(P.z>=edge&&W.door<.86){jam=true;return 1}return P.z>=edge&&W.door>=1||(W.door>=1&&P.z>-1.6)});
  btn([]);p.walk=.15;
  if(jam){ // krijesa e kap derën me duar
    if(W.door<.3){await kill(p,p.e.k=='B'?why+' hyri para se të mbyllej dera.':why);return}
    W.door=.7;G.hp-=8;W.dent(.8);Snd.bang(1);W.shake=1;p.reach=1;P.z=edge+.18;const B=$('push');B.hidden=false;B.className='mash';$('pt').textContent='SHTYPE SHPEJT!';let f=.35;act.push=()=>{f+=.085;W.shake=Math.max(W.shake,.35);Snd.step(.4);if(navigator.vibrate)try{navigator.vibrate(12)}catch{}};let t=0,gr=0;
    const ok=await until(dt=>{t+=dt;gr+=dt;f-=dt*(.2+G.i*.006);W.door=.62+.34*T.MathUtils.clamp(f,0,1)+Math.sin(t*30)*.006;W.push=-.08*f;$('ring').style.setProperty('--p',T.MathUtils.clamp(f,0,1));if(gr>1){gr=0;Snd.growl(.7,.9,b.p);G.hp-=2;hud()}return f>=1?'ok':f<=0||G.hp<=0?'no':0});
    B.hidden=true;W.push=0;if(ok=='no'){await kill(p,p.e.k=='B'?why+' e hapi derën me duar.':why);return}W.door=1;Snd.bang(.8);hud()}
  W.door=1;p.reach=crawl?0:1;P.z=crawl?-1.15:-1.02;await siege(p,b,hits+(G.i>12?1:0),why);
}
async function siege(p,b,hits,why){
  const B=$('push');B.hidden=false;B.className='time';G.seen??=0;if(G.seen++<2)tip('Shtyje derën kur unaza të bjerë mbi rrethin e kuq');
  for(let i=0;i<hits;i++){
    $('pt').textContent='PRIT…';await sleep(rnd(.35,.85));Snd.growl(.5,.8,b.p);const d=Math.max(.72,1.15-G.i*.018);let t=0,res=0;$('pt').textContent='SHTYJE';
    act.push=()=>{if(!res)res=t/d>.72?1:-1;B.classList.add(res>0?'ok':'bad')};
    await until(dt=>{t+=dt;$('ring').style.setProperty('--r',Math.max(0,1-t/d));return t>=d});act.push=null;
    const good=res>0,q=good?.3:1;G.hp-=good?3:17+G.i*.35+(b.p<.6?5:0);W.dent(good?.25:rnd(.6,1));W.off[0]=good?.6:1.6;W.shake=good?.6:1.35;Snd.bang(good?.55:1.1);if(!good)Snd.scrape();if(navigator.vibrate)try{navigator.vibrate(good?30:120)}catch{}
    B.classList.remove('ok','bad');W.gap=G.hp<50?(50-Math.max(G.hp,0))/50*.12:0;if(G.hp<40&&p.pose!='crawl')p.root.position.z=-.72;document.body.classList.toggle('hurt',G.hp<30);hud();
    if(G.hp<=0){B.hidden=true;await breach(p,why);return}
  }
  B.hidden=true;Snd.hum(.2);W.ride=true;say('','Dera mbajti. Lifti po zbret.',2);G.killed++;if(p.e.k=='M')tip('Shenja: '+why);p.face.scream=.4;await sleep(1);p.root.visible=false;
}
async function breach(p,why){Snd.bang(1.3);Snd.snap();W.broken=1;W.flyT=0;W.shake=2;p.root.position.z=-1;await sleep(.35);await kill(p,'Dera u thye. '+(p.e.k=='B'?why+' hyri brenda.':why))}
async function inside(p,e){Snd.hum(.16);W.ride=true;W.yaw=0;await sleep(1.7);say('','…',1);Snd.snap();W.powerT=0;W.torchOn=0;W.ride=false;Snd.hum(0);await sleep(1.5);Snd.heart();await sleep(1);Snd.heart();await sleep(.7);p.root.position.set(0,0,.35);p.root.rotation.y=0;await kill(p,'E lejove brenda. '+SIGN[e.sg].w)}
async function kill(p,why){
  btn([]);$('push').hidden=true;$('tip').classList.remove('on');$('sub').classList.remove('on');document.body.classList.remove('hurt');W.scare=1;W.zoom=0;W.torchOn=1;W.powerT=.25;W.aim.set(0,0);p.root.visible=true;p.halt=true;p.mv=(p.mv||0)+1;p.pose='stand';p.reach=.8;p.o.lean=.12;p.o.fast=20;if(p.e.k=='M')reveal(p);else{p.face.scream=1.1;Snd.scream()}
  if(W.door>.4&&!W.broken){W.door=Math.min(W.door,.45)}const P=p.root.position,z0=Math.max(P.z,-.8);let t=0;P.x=0;p.root.rotation.y=0;const hp=new T.Vector3();
  await until(dt=>{t+=dt;const k=Math.min(1,t/.42);P.z=z0+(1.02-z0)*k*k;W.shake=1.5;p.b.head.getWorldPosition(hp);const d=Math.max(.3,1.72-hp.z);W.pitch=Math.atan2(hp.y+.06-1.6,d)*k;W.aimS.set(0,0);return t>1.5});
  Snd.dead();G.on=false;const r=++run;$('hud').hidden=true;$('fade').classList.add('on');setTimeout(()=>{if(r!=run)return;clearAll();W.resetDoor();W.door=0;W.build('bodrum',13);over(false,why)},900);
}
function over(win,why){
  const n=G.saved.length;if(!best||n>best.n||(win&&!best.w)){best={n:Math.max(n,best?.n||0),w:win||best?.w||false};save()}
  $('et').textContent=win?(n==12?'I shpëtove të gjithë':'Kati 0'):'Lifti u ndal në katin '+G.floor;$('ew').textContent=why;$('es').textContent=n;$('el').textContent=G.lost;$('ek').textContent=G.killed;
  $('names').textContent=n?G.saved.map(i=>H[i].n).join(', '):'Askush';$('again').hidden=win||!G.cp||G.cp.i==0;if(!$('again').hidden)$('again').textContent='Vazhdo nga kati '+(20-G.cp.i);$('end').hidden=false;$('fade').classList.remove('on');$('end').classList.toggle('win',win)}
async function finish(){W.ride=true;Snd.hum(.16);W.gap=0;await sleep(2);G.floor=0;W.show(0);hud();W.dawn();Snd.ding();await sleep(.7);W.ride=false;await doors(0,1.6);Snd.dawn();const l=ins.slice();l.forEach((p,i)=>{setTimeout(()=>{p.halt=false;move(p,0,.1,1).then(()=>move(p,(i-.5)*.5,-7,1.2)).catch(()=>{})},400+i*1300)});await sleep(5.5);G.on=false;$('hud').hidden=true;over(true,G.saved.length==12?'Asnjë njeri nuk mbeti lart.':'Dielli po lind. '+(12-G.saved.length)+' njerëz mbetën lart.')}
async function menu(){run++;G={saved:[],hp:100};clearAll();$('hud').hidden=true;$('end').hidden=true;$('menu').hidden=false;$('best').textContent=best?'Rekordi yt: '+best.n+' nga 12 të shpëtuar':'';W.resetDoor();W.build('banesa',13);W.door=0;const r=run;try{const p=await make({k:'M',id:'biznesi',sg:'krah'});if(r!=run){p.dispose();return}cur=p;p.root.position.set(0,0,-3.1);p.face.grin=.8;W.s.add(p.root)}catch{$('ld').textContent='Modelet nuk u ngarkuan. Rifresko faqen.';return}$('ld').hidden=true;$('go').hidden=false}
function tick(n){requestAnimationFrame(tick);step(Math.min(.05,(n-last)/1000||.016));last=n}
let slow=0,fc=0;const hv=new T.Vector3();
function step(dt){
  if(document.hidden)return;for(const f of[...movers])f(dt);const cam=W.c.position;if(cur){cur.update(dt,cam);W.headY=cur.b.head.getWorldPosition(hv).y+.08;W.near=cur.root.visible?cam.z-cur.root.position.z:6}else W.near=3;for(const p of ins)p.update(dt,p.lookD||(p.lookD=new T.Vector3(p.root.position.x*.4,1.5,-2)));W.frame(dt);
  // telefonat e ngadaltë: më pak piksela
  if(++fc>40&&W.pr>.9){slow=slow*.96+dt*.04;if(slow>.034&&fc>120){W.pr=Math.max(.85,W.pr*.8);W.r.setPixelRatio(W.pr);W.size();fc=0;slow=0;if(W.pr<1.05)W.torch.castShadow=false}}
}
const cvs=$('c');cvs.addEventListener('pointermove',e=>{if(e.pointerType=='mouse'||e.buttons||e.pressure)W.aim.set(e.clientX/innerWidth*2-1,1-e.clientY/innerHeight*2)});cvs.addEventListener('pointerdown',e=>W.aim.set(e.clientX/innerWidth*2-1,1-e.clientY/innerHeight*2));
for(const k of['ask','let','shut'])$(k).onclick=()=>act[k]&&act[k]();
$('push').addEventListener('pointerdown',e=>{e.preventDefault();act.push&&act.push()});
addEventListener('keydown',e=>{if(e.repeat)return;const k=e.code;if(k=='Space'||k=='KeyF'){if(!$('push').hidden){e.preventDefault();act.push&&act.push()}else if(!$('shut').hidden&&!$('acts').hidden){e.preventDefault();$('shut').click()}}if(k=='KeyE'&&!$('let').disabled&&!$('acts').hidden)$('let').click();if(k=='KeyQ'&&!$('acts').hidden&&!$('ask').hidden)$('ask').click()});
$('go').onclick=()=>{Snd.init();start()};$('again').onclick=()=>{Snd.init();start(1)};$('new').onclick=()=>{Snd.init();start()};$('mute').onclick=()=>{$('mute').textContent=Snd.mute()?'Zëri: po':'Zëri: jo'};
W=new World(cvs);addEventListener('contextmenu',e=>e.preventDefault());
window.__g={W,step,get G(){return G},get cur(){return cur},get ins(){return ins},get act(){return act},start,menu,get near(){return near},H,make};
menu();if(!window.__noraf)requestAnimationFrame(tick);
}
