// Jehona: e verbër, me sy të lidhur; e dëgjon zërin e dikujt dhe e përsërit prapa derës. Lojtari e krahason çka thotë me kartelën dhe vendos a e hap.
import * as T from 'three';
import {H,KUSH,Z,VEQ} from './rregulla.js';
import {onBone} from './lugati.js';
import {fytyra} from './njerez.js';
const $=i=>document.getElementById(i),V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),rnd=(a,b)=>a+Math.random()*(b-a);
// leckë e vjetër me dy njolla aty ku janë sytë dhe rrjedhë poshtë tyre
const lecka=()=>{const c=document.createElement('canvas');c.width=1024;c.height=128;const g=c.getContext('2d');g.fillStyle='#8d877a';g.fillRect(0,0,1024,128);
  for(let y=0;y<128;y+=2){g.fillStyle=`rgba(${y%4?30:220},${y%4?26:212},${y%4?20:195},${rnd(.05,.16)})`;g.fillRect(0,y,1024,1)}for(let x=0;x<1024;x+=3){g.fillStyle=`rgba(20,18,14,${rnd(.02,.12)})`;g.fillRect(x,0,1,128)}
  for(let i=0;i<60;i++){const r=rnd(8,46);g.fillStyle=`rgba(${rnd(40,70)|0},${rnd(30,46)|0},24,${rnd(.04,.16)})`;g.beginPath();g.ellipse(rnd(0,1024),rnd(0,128),r,r*.5,rnd(0,3),0,7);g.fill()}
  for(const y of[34,66,94]){g.strokeStyle='rgba(18,14,10,.5)';g.lineWidth=2.5;g.beginPath();g.moveTo(0,y+rnd(-4,4));for(let x=0;x<=1024;x+=64)g.lineTo(x,y+Math.sin(x*.012+y)*7);g.stroke()}
  for(const x of[512-66,512+66]){for(const[r,a,k]of[[46,.55,'70,8,6'],[33,.8,'46,4,3'],[19,.95,'14,2,2']]){const q=g.createRadialGradient(x,62,r*.25,x,62,r);q.addColorStop(0,`rgba(${k},${a})`);q.addColorStop(1,`rgba(${k},0)`);g.fillStyle=q;g.fillRect(x-60,0,120,128)}for(let i=0;i<5;i++){const u=x+rnd(-15,15);g.strokeStyle=`rgba(48,5,4,${rnd(.5,.9)})`;g.lineWidth=rnd(2,5);g.beginPath();g.moveTo(u,66);g.lineTo(u+rnd(-4,4),rnd(100,128));g.stroke()}}
  const t=new T.CanvasTexture(c);t.colorSpace=T.SRGBColorSpace;t.anisotropy=4;return t};
export function jehona(p){
  const hd=p.h.parts.find(q=>q.k=='head').g.attributes.position,E=V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b.LEye)].clone().invert()),R_=V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b.REye)].clone().invert()),y0=(E.y+R_.y)/2,geos=[],tx=lecka();
  // rrezja e kokës sipas këndit, në lartësinë e syve
  let zb=9,zf=-9;for(let i=0;i<hd.count;i++)if(Math.abs(hd.getY(i)-y0)<.03){zb=Math.min(zb,hd.getZ(i));zf=Math.max(zf,hd.getZ(i))}const zc=(zb+zf)/2,NA=48,rr=(a,y)=>{let m=0;for(let i=0;i<hd.count;i++){const dy=Math.abs(hd.getY(i)-y);if(dy>.011)continue;const x=hd.getX(i),z=hd.getZ(i)-zc,d=Math.abs(Math.atan2(Math.sin(Math.atan2(x,z)-a),Math.cos(Math.atan2(x,z)-a)));if(d<.10)m=Math.max(m,Math.hypot(x,z))}return m||.08};
  const g=onBone(p,'Head'),M=new T.MeshStandardMaterial({map:tx,roughness:.95,side:T.DoubleSide});p.mats.push(M);const add=x=>{geos.push(x);const m=new T.Mesh(x,M);m.castShadow=m.receiveShadow=true;m.frustumCulled=false;g.add(m)};
  // rreshtat e shiritit: pak të rrudhur, që të mos duket si unazë
  const RW=5,hh=.021,pos=[],uv=[],ix=[],Q=[];for(let j=0;j<=RW;j++){Q[j]=[];const y=y0+.003+hh-2*hh*j/RW;for(let i=0;i<=NA;i++)Q[j][i]=rr(i/NA*Math.PI*2,y);
    // te veshët shiriti kalon drejt, veshi shtypet nën të
    for(const[u,v]of[[9,18],[30,39]])for(let i=u+1;i<v;i++)Q[j][i]=Q[j][u]+(Q[j][v]-Q[j][u])*(i-u)/(v-u)+.004*Math.sin(Math.PI*(i-u)/(v-u))}
  const RB=(a,y)=>{const f=((a/(Math.PI*2)%1+1)%1)*NA,i=f|0,t=f-i,j=Math.max(0,Math.min(RW,(y0+.003+hh-y)/(2*hh)*RW)),k=Math.min(RW-1,j|0),w=j-k,q=(m,n)=>Q[m][n%NA];return(q(k,i)*(1-t)+q(k,i+1)*t)*(1-w)+(q(k+1,i)*(1-t)+q(k+1,i+1)*t)*w};
  for(let j=0;j<=RW;j++)for(let i=0;i<=NA;i++){const a=i/NA*Math.PI*2;let r=(Q[j][(i-1+NA)%NA]+Q[j][(i+1)%NA])/2;r=Math.max(r,Q[j][i%NA],(Q[Math.max(0,j-1)][i%NA]+Q[Math.min(RW,j+1)][i%NA])/2)+.0028+.0011*Math.sin(a*5+j*1.7)+(j%2?.0011:0);pos.push(Math.sin(a)*r,y0+.003+hh-2*hh*j/RW+.0025*Math.sin(a*3+1),zc+Math.cos(a)*r);uv.push(.5+(a>Math.PI?a-Math.PI*2:a)/(Math.PI*2)*.92,1-j/RW)}
  for(let j=0;j<RW;j++)for(let i=0;i<NA;i++){const a=j*(NA+1)+i,b=a+NA+1;ix.push(a,b,a+1,a+1,b,b+1)}
  const mk=(P,U,I)=>{const x=new T.BufferGeometry();x.setAttribute('position',new T.Float32BufferAttribute(P,3));x.setAttribute('uv',new T.Float32BufferAttribute(U,2));x.setIndex(I);x.computeVertexNormals();return x};add(mk(pos,uv,ix));
  // flokët dhe veshët shtypen nën shirit
  for(const q of p.h.parts){if(q.k!='head'&&q.k!='opacity')continue;const P=q.g.attributes.position;for(let i=0;i<P.count;i++){const y=P.getY(i),e=Math.abs(y-y0-.003)-hh;if(e>.02)continue;const x=P.getX(i),z=P.getZ(i)-zc,r=Math.hypot(x,z),m=RB(Math.atan2(x,z),y)+.0006,k=e<=.002?1:1-(e-.002)/.018;if(r>m){const f=1+(m/r-1)*k*k*(3-2*k);P.setXYZ(i,x*f,y,zc+z*f)}}P.needsUpdate=true}
  // dy skaje që varen anash fytyrës
  for(const[s,L,w,kt]of[[1,.24,.017,.0],[1,.17,.014,.35],[-1,.12,.012,.1]]){const a0=s*(1.35+kt),P=[],U=[],I=[],N=12;for(let k=0;k<=N;k++){const t=k/N,y=y0-t*L,r=rr(a0,Math.max(y,y0-.09))+.008+.01*t,a=a0+.05*Math.sin(t*5+kt*9);for(const e of[-1,1]){P.push(Math.sin(a)*r+Math.cos(a)*e*w*(1-.35*t),y,zc+Math.cos(a)*r-Math.sin(a)*e*w*(1-.35*t)+.004*Math.sin(t*9));U.push(.08+(e+1)*.03+kt*.1,1-t)}if(k<N){const h=k*2;I.push(h,h+1,h+2,h+2,h+1,h+3)}}add(mk(P,U,I))}
  // rrobat e zbehura, lëkura si dyll
  for(const m of p.mats){m.userData.u?.uCloth?.value.setRGB?.(2.5,2.7,2.75)}
  p.root.scale.setScalar(1.12);const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone){geos.forEach(x=>x.dispose());tx.dispose()}d0()};return p}

// ---------- zëri prapa derës
export function zeri(L){
  const{W,S,sleep,talk,tip,sub,zo,pick,emri,ka,zgjidh,buzz,btn}=L,K=$('krt'),N0=24,ka2=id=>S.line(id,'r1')&&S.line(id,'r2');let z=null;
  // kush flet: i vërteti është dikush që mbeti jashtë dhe s'kthehet vetë më vonë; i rremi merr zërin e kujtdo që e njeh lojtari
  // (edhe të atyre që u lanë jashtë të kafshuar); kur s'ka mbetur askush jashtë, zëri i vërtetë është i dikujt që s'është takuar ende
  function zgjidhe(e){const G=L.G,dk=G.test?[]:G.deck,v=dk.slice(G.i+1),pr=dk.slice(0,G.i),nj=a=>a[L.rasti()*a.length|0],lir=id=>H[id]&&ka2(id)&&!G.saved.includes(id),J=G.jashte.filter(x=>lir(x.id)),T_=J.filter(x=>!v.some(q=>q.id==x.id)&&!pr.some(q=>q.id==x.id&&q.k=='M')),K=pr.flatMap((q,i)=>q.k=='M'&&lir(q.id)&&!J.some(x=>x.id==q.id)?[{id:q.id,i}]:[]),A=[...J,...K],B=G.saved.filter(ka2);
    if(e.t==1){
      if(T_.length){const x=nj(T_);return z={id:x.id,t:1,ku:'jashte',i:x.i}}
      // vjen para radhës së vet; në vend të tij, më poshtë pret një zombi
      const nb=i=>[i-1,i+1].filter(j=>/[BDJ]/.test(dk[j]?.k)).length,R=dk.map((q,i)=>({q,i})).filter(({q,i})=>i>G.i+1&&q.k=='H'&&!q.again&&!q.dr&&!VEQ.includes(q.id)&&!/vajza|vrapuesja|puntori/.test(q.id)&&lir(q.id)),mn=Math.min(...R.map(x=>nb(x.i))),x=nj(R.filter(x=>nb(x.i)==mn));
      if(x){G.deck=[...dk];G.deck[x.i]={k:'B',id:nj(['z1','z2','z3','z4']),...(x.q.kl?{kl:x.q.kl}:{})};return z={id:x.q.id,t:1,ku:'pa'}}}
    if(A.length&&(!B.length||L.rasti()<.72)){const x=nj(A);return z={id:x.id,t:2,ku:'jashte',i:x.i}}
    if(B.length)return z={id:nj(B),t:2,ku:'lift'};
    const U=Object.keys(H).filter(id=>ka2(id)&&!v.some(q=>q.id==id));return z={id:nj(U.length?U:['roja']),t:2,ku:'pa'}}
  // kartela me fytyrën dhe çka dihet për të; në "Nata e fundit" duhet mbajtur mend
  function kartela(z){const el=(n,k,t)=>{const e=document.createElement(n);e.className=k;if(t)e.textContent=t;return e},s=el('span','');s.append(el('b','',H[z.id][0]));if(L.G.ve!='nata')s.append(el('em','',KUSH[z.id]));s.append(el('span',z.ku=='lift'?'kq':'gj',z.ku=='jashte'?'E le jashtë në katin '+(N0-z.i):z.ku=='lift'?'Është këtu, në lift':'Nuk e ke takuar'));K.replaceChildren(fytyra(z.id),s);K.hidden=false}
  const trokit=async(n,g=1)=>{for(let i=0;i<n;i++){S.play(pick(['kn1','kn2','kn3']),{k:1,g:1.2*g});W.shake=Math.max(W.shake,.22);W.off[0]=.5;await sleep(.1);W.off[0]=0;await sleep(.34)}};
  // goditje e fortë në derë kur e pyet krijesën; kthen true kur dera thyhet
  const godit=()=>{const t=L.dem(4.2);W.dent(.45);W.off=[.4,.4];W.shake=.65;S.zo('dz',{g:1});buzz(35);sleep(.11).then(()=>W.off=[0,0]).catch(()=>{});L.cara();L.hud();return t};
  const PY=[['q1','who','ek'],['q3','bite','ek3'],['im2','hi','ev']];
  async function kati(p,e,r){
    const G=L.G,P=p.root.position,f=z.t==2,b=Z.z7,nm=emri(z.id),fol=async k=>{const l=await L.pas(S.say(z.id,k,{k:1,g:z.id=='zekri'?1.7:1.25}),r);if(!l)return;sub('Prapa derës',l.t,l.d+1);p.say(l);await sleep(l.d+.15)};
    P.set(0,0,f?-1.35:-1.15);p.root.rotation.y=0;p.root.visible=true;p.look=null;p.play(f?'z_idle':'nerv',0);p.known=1;S.muffle(.42);S.loop('dread',.14,1);
    try{
      await sleep(.5);await trokit(2);kartela(z);await fol(f&&z.ku!='lift'?'r2':'r1');
      if(!G.kshJ){G.kshJ=1;tip(G.ve=='nata'?'Mbaj mend kush ishte. A përputhet çka thotë?':'Krahasoje çka tha me kartelën.',5)}
      if(z.ku=='lift'){const q=L.ins.find(q=>q.e.id==z.id);await sleep(.25);if(q){W.yaw=q.root.position.x>0?-.55:.55;W.tI=8;q.look=null;q.face={browUp:.9,wide:.7,frown:.4}}if(q)await talk(q,'kt',{clip:'plead'});else{const l=await L.pas(S.say(z.id,'kt',{g:1}),r);if(l){sub(nm,l.t,l.d+.8);await sleep(l.d+.1)}}W.yaw=0;W.tI=15}
      else if(ka('gruaja'))tip(f?'Drita: ky zë është i rremë!':'Drita: ky zë është i vërtetë.',4.5);
      const Q=z.ku=='pa'?PY.slice(0,2):PY,mx=(23+(ka('valbona')?9:0))*L.ve().koha;let py=0,t=mx,k,nz=3;
      for(;;){const q=Q[py];k=await zgjidh([q&&['pyet',S.line('ti',q[0]).t],['hap','Hape derën'],['jo','Mos e hap',1]],t,'vone',dt=>{t-=dt;if((nz-=dt)<0){nz=2.2+Math.random()*2.6;if(Math.random()<.5)trokit(1,.8).catch(()=>{});else zo(null,['gz','gz','sz'],{g:.18+.10*py})}},mx);
        if(k!='pyet')break;py++;G.pye++;await talk(null,q[0],{gap:.2});await fol(q[f?2:1]);t-=1.5;if(f&&py>1){await sleep(.15);zo(p,'hz',{g:1});if(godit()){K.hidden=true;await L.breach(p,b.n);return}}if(t<3)t=3}
      K.hidden=true;
      if(k=='hap'){
        S.loop('dread',f?.3:0,1);S.muffle(0);W.hallT=.8;W.flick=f?.2:.03;
        if(f){G.q=0;W.tI=24;await L.doors(0,1.25);W.zoom=.35;const l=await L.pas(S.say(z.id,'ev',{k:1,g:1.2}),r);if(l){sub(nm+'?',l.t,1.6);p.say(l)}await sleep(1.15);S.cut(z.id);p.sp=null;W.zoom=0;await L.assault(p,b.v,b.hits,b.n,true);S.loop('dread',0,2);return}
        p.face={browUp:.8,smile:.35};W.tI=24;await L.doors(0);let c=null;
        if(G.saved.length>=L.vend()){const act=L.act;act.let=L.lejo(1,()=>c='let');act.shut=()=>c='shut';act.ask=null;$('let').disabled=false;btn(['let','shut']);let w=0;await L.until(dt=>(w+=dt)>30||c);btn([])}else c='let';
        if(c=='let'){await L.zbresin(r,p);await L.hyn(p,{k:'H',id:z.id,again:z.ku=='jashte'?1:0},'fast');await L.doors(1);S.muffle(1);S.loop('lift',.6);tip('Ishte vërtet '+nm+'. Mirë që e hape.',4);if(z.ku=='jashte')L.arrit('kthimi');return}
        await L.doors(1);S.muffle(1);await largohet(p,nm);return}
      if(f){ // nuk iu hap: tërbohet dhe e godet derën
        if(k=='jo')await talk(null,'im1',{gap:.1});S.cut(z.id);S.muffle(.6);p.face={jaw:.9,sneer:.8,stretch:.4,browDown:.5};p.fcS=8;P.z=-.9;p.play('z_bang',.2,1.5);zo(p,'rz',{g:1.3});await L.siege(p,b,1,b.n+' e imiton zërin e atyre që i njeh. Nuk të mashtroi.');L.arrit('jehona');return}
      if(k=='jo')await talk(null,pick(['no1','no2']),{gap:0});await fol('no');await largohet(p,nm);
    }finally{K.hidden=true}}
  // i vërteti mbeti jashtë edhe herën e dytë
  async function largohet(p,nm){L.G.q=0;S.loop('dread',0,2);S.muffle(1);await trokit(2,1.1);S.var('hu',5,{k:1,g:1.1});zo(null,'rz',{g:.75,d:.25});zo(null,'mz',{g:.7,d:.8});p.root.visible=false;if(z.ku=='jashte')tip('Ishte vërtet '+nm+'. Prapë mbeti jashtë.',4.5);else L.humb(p,{k:'H',id:z.id},'Ishte vërtet '+nm+'. E humbe.');await sleep(1.7)}
  return{zgjidhe,kati,get z(){return z}}}
