// Dalja në korridor: lojtari del vetë, merr çka mundet nga dyshemeja dhe kthehet para se të arrijnë zombitë.
// Koha niset me hapin e parë. Kamera ecën vërtet nëpër korridor; në kthim ecën mbrapsht dhe i sheh ata që vijnë.
import * as T from 'three';
import {Z} from './rregulla.js';
import {KZ} from './world.js';
const $=i=>document.getElementById(i),V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),cl=(x,a,b)=>x<a?a:x>b?b:x;
const GJ={bat:['Bateria','+50%'],kuti:['Ndihma e parë','+1'],vegla:['Veglat','Dera +30%']};
// ---------- sendet
const cv=(w,h,f)=>{const c=document.createElement('canvas');c.width=w;c.height=h;f(c.getContext('2d'),w,h);const t=new T.CanvasTexture(c);t.colorSpace=T.SRGBColorSpace;t.anisotropy=4;return t};
// gërvishtje, pluhur dhe skaje të ngrëna mbi ngjyrën
const vjet=(g,w,h,n,b='255,250,240')=>{for(let i=0;i<n;i++){const x=Math.random()*w,y=Math.random()*h,a=Math.random()*6.3,l=6+Math.random()*w*.16;g.strokeStyle=`rgba(${Math.random()<.5?b:'10,8,6'},${.08+Math.random()*.28})`;g.lineWidth=.6+Math.random()*1.6;g.beginPath();g.moveTo(x,y);g.lineTo(x+Math.cos(a)*l,y+Math.sin(a)*l);g.stroke()}
  const q=g.createLinearGradient(0,0,0,h);q.addColorStop(0,'rgba(0,0,0,0)');q.addColorStop(.7,'rgba(20,14,8,.10)');q.addColorStop(1,'rgba(18,12,7,.55)');g.fillStyle=q;g.fillRect(0,0,w,h);for(let i=0;i<w*.9;i++){g.fillStyle=`rgba(22,16,10,${Math.random()*.35})`;const e=Math.random()*4|0,x=e<2?Math.random()*w:e==2?Math.random()*5:w-Math.random()*5,y=e<2?(e?h-Math.random()*7:Math.random()*5):Math.random()*h;g.fillRect(x,y,1+Math.random()*3,1+Math.random()*3)}};
function ndert(k){
  const g=new T.Group(),D=[],M=(c,r=.55,m=0,map)=>{const x=new T.MeshStandardMaterial({color:c,roughness:r,metalness:m,envMapIntensity:.7,...(map?{map}:{})});D.push(x);if(map)D.push(map);return x},add=(geo,m,x=0,y=0,z=0,rx=0,ry=0,rz=0)=>{const q=new T.Mesh(geo,m);D.push(geo);q.position.set(x,y,z);q.rotation.set(rx,ry,rz);q.castShadow=q.receiveShadow=true;g.add(q);return q},B=(a,b,c)=>new T.BoxGeometry(a,b,c),C=(r,h,n=14,r2=r)=>new T.CylinderGeometry(r2,r,h,n),chrome=M('#b9bbbd',.28,.95),zi=M('#17181a',.6);
  // një kuti me fytyrë të vizatuar përpara, anash e lart me ngjyrën e vet
  const kuti=(w,h,d,f,c,r,m,y)=>{const s=M(c,r,m);add(B(w,h,d),[s,s,s,s,f,s],0,y)};
  if(k=='bat'){
    const f=M('#fff',.5,.1,cv(256,360,(c,w,h)=>{c.fillStyle='#1a1b1d';c.fillRect(0,0,w,h);c.fillStyle='#e0a513';c.fillRect(0,0,w,h*.42);c.fillStyle='#c8281a';c.fillRect(0,h*.42,w,16);c.fillStyle='#14110c';c.font='800 104px "Saira Semi Condensed",Arial,sans-serif';c.textAlign='center';c.fillText('6V',w/2,h*.33);c.fillStyle='#f0e3c0';c.beginPath();c.moveTo(w*.56,h*.55);c.lineTo(w*.32,h*.77);c.lineTo(w*.47,h*.77);c.lineTo(w*.41,h*.94);c.lineTo(w*.68,h*.70);c.lineTo(w*.52,h*.70);c.closePath();c.fill();vjet(c,w,h,46)}));
    kuti(.15,.20,.15,f,'#1c1d20',.5,.1,.10);add(B(.152,.012,.152),zi,0,.204);for(const x of[-.038,.038]){add(C(.017,.034,12,.007),chrome,x,.226);add(C(.02,.008),chrome,x,.212)}}
  if(k=='kuti'){
    const f=M('#fff',.42,.1,cv(384,280,(c,w,h)=>{c.fillStyle='#14804a';c.fillRect(0,0,w,h);c.fillStyle='#f4f3ea';const x=w/2,y=h*.47,a=78,b=27;c.fillRect(x-a,y-b,a*2,b*2);c.fillRect(x-b,y-a,b*2,a*2);c.strokeStyle='rgba(0,0,0,.35)';c.lineWidth=3;c.strokeRect(7,7,w-14,h-14);c.fillStyle='#f4f3ea';c.font='700 27px "Saira Semi Condensed",Arial,sans-serif';c.textAlign='center';c.fillText('NDIHMA E PARË',x,h-24);vjet(c,w,h,60)}));
    kuti(.36,.26,.13,f,'#126e40',.45,.1,.13);add(B(.364,.006,.134),zi,0,.19);for(const x of[-.11,.11])add(B(.035,.045,.008),chrome,x,.19,.068);add(new T.TorusGeometry(.055,.009,8,16,Math.PI),zi,0,.26)}
  if(k=='vegla'){
    const f=M('#fff',.38,.35,cv(448,200,(c,w,h)=>{c.fillStyle='#a51c14';c.fillRect(0,0,w,h);c.fillStyle='rgba(0,0,0,.25)';c.fillRect(0,h*.30,w,5);c.fillStyle='#e8dcc4';c.font='800 58px "Saira Semi Condensed",Arial,sans-serif';c.textAlign='center';c.fillText('VEGLA',w/2,h*.74);vjet(c,w,h,110)}));
    kuti(.46,.17,.21,f,'#97190f',.4,.35,.085);const s=M('#8c170e',.4,.35);add(B(.46,.022,.21),s,0,.181);add(B(.40,.034,.13),s,0,.207);for(const x of[-.12,.12]){add(B(.04,.06,.012),chrome,x,.165,.108);add(C(.007,.05,8),chrome,x*.92,.246)}add(C(.011,.25,10),zi,0,.27,0,0,0,Math.PI/2);
    // çelësi rri jashtë, që të kuptohet prej larg çka është
    add(B(.20,.014,.026),chrome,.05,.231,.045,0,.25);add(new T.TorusGeometry(.021,.009,8,14,4.4),chrome,-.055,.231,.071,Math.PI/2,0,.6)}
  // shkëlqim i lehtë që sendi të gjendet me sy në gjysmëterr
  const gl=cv(64,64,(c,w)=>{const q=c.createRadialGradient(32,32,1,32,32,32);q.addColorStop(0,'rgba(255,240,205,1)');q.addColorStop(.25,'rgba(255,225,170,.35)');q.addColorStop(1,'rgba(255,220,160,0)');c.fillStyle=q;c.fillRect(0,0,w,w)}),sm=new T.SpriteMaterial({map:gl,blending:T.AdditiveBlending,transparent:true,depthWrite:false,opacity:0});D.push(gl,sm);const sp=new T.Sprite(sm);sp.scale.setScalar(.62);sp.position.y=.16;g.add(sp);
  g.traverse(o=>o.frustumCulled=false);return{k,g,sp,D,hiq(){g.removeFromParent();for(const x of D)x.dispose()}}}

export function korridori(L){
  const{W,S,sleep,until,talk,tip,zo,rnd,pick,ka,buzz}=L,U=$('zgj');let R=[],qel=null,st=null;const nd=V();
  const hiq=()=>{for(const x of R)x.hiq();R=[];qel=null;st=null;U.classList.remove('dal','ngut','af')};
  // sendet krijohen bashkë me zombitë, që të jenë gati para se të hapet dera; vendet ndërrohen çdo herë
  function sende(e){hiq();const K=e.s||['bat','kuti','vegla'],zz=[-2.5,-4.4,-6.4],xx=[.46,-.30,.40];K.forEach((k,i)=>{const x=ndert(k),g=x.g;x.x=xx[i]*(k=='vegla'?.9:1);x.z=zz[i];g.position.set(x.x,0,x.z);g.rotation.y=(x.x>0?-1:1)*rnd(.10,.34);g.userData.act=1;W.s.add(g);R.push(x)})}
  // prekja mbi një send në pamje e zgjedh atë
  function prek(x,y){if(!st)return;let b=null,m=66;for(const q of R){if(q.m)continue;nd.set(q.x,.16,q.z).project(W.c);if(nd.z>1)continue;const d=Math.hypot((nd.x+1)/2*innerWidth-x,(1-nd.y)/2*innerHeight-y);if(d<m){m=d;b=q}}if(b)zgjedh(b.k)}
  function zgjedh(k){if(!st||st.mb)return;if(k=='kthehu'){if(W.pos.z>1.3&&!st.ec){st.mb=1;return}qel='kthehu'}else if(R.some(q=>q.k==k&&!q.m)&&(!st.mk||st.mk>.42))qel=k;st.nis=1;butonat()}
  const butonat=()=>{const jasht=st.nis&&(W.pos.z<1.3||st.ec),s=Math.max(0,Math.ceil(st.T-st.t));for(const b of U.children){const k=b.dataset.k;if(k=='kthehu'){const t=jasht?'Kthehu në lift ('+s+')':'Mbylle derën';if(b.textContent!=t)b.textContent=t}else{const q=R.find(q=>q.k==k);b.disabled=!q||!!q.m;b.classList.toggle('po',qel==k)}}};
  // efekti i sendit
  function merr(k){const G=L.G;st.marr++;if(k=='bat'){G.bat=Math.min(100,G.bat+50);S.play('click',{g:1});tip('Bateria: +50%',2.6)}
    else if(k=='kuti'){G.kuti++;S.play('sm2',{g:1});tip('Ndihma e parë: +1',2.6)}
    else{S.play('tool',{g:.8});G.hp=Math.min(100,G.hp+30);W.resetDoor();G.cara=0;for(let i=100;i>G.hp+8;i-=14)W.dent(.5);L.cara();tip('Veglat: dera +30%',2.6)}
    buzz(20);L.hud();if(st.marr==1)talk(null,'ko2',{gap:0}).catch(()=>{})}
  async function kati(p,e,r){
    const G=L.G,b=Z[p.e.id],q=p.shoku,P=p.root.position,Q=q?.root.position,C=W.pos,ve=L.ve(),kr=ka('vrapuesja')||ka('esati')?7:0;
    st={t:0,T:Math.round(20*ve.koha)+kr,nd:ve.koha<1?1.08:1,nis:0,ec:0,mk:0,marr:0,mb:0,v:0,h:0,k:0,ul:0};
    const ecj=(a,z)=>{const n=z.low?'z_crawl':'z_walk',c=a.clip(n);return{n,v:c.v*(a.leg*100/c.leg)}},A=[{p,P,b,z0:-11.3,x:rnd(-.2,.2),w:ecj(p,b)}];if(q)A.push({p:q,P:Q,b:Z[q.e.id],z0:-11.85,x:A[0].x>0?-.55:.55,w:ecj(q,Z[q.e.id]),dy:1});
    // rrinë në fund të korridorit me shpinë; i zgjon zhurma
    for(const a of A){a.P.set(a.x,0,a.z0);a.p.root.rotation.y=a.dy?2.5:3.6;a.p.root.visible=true;a.p.look=null;a.p.lookW=0;a.p.play(a.b.low?'z_crawl':'z_idle',0,a.b.low?.12:.8);a.v=0;a.nz=rnd(.5,1.6);a.sd=0;a.p.root.updateMatrixWorld()}
    W.hallT=.66;W.flick=.13;W.tI=34;S.loop('dread',.12,1);await L.doors(0,1.1);
    U.replaceChildren(...[...R.map(x=>x.k),'kthehu'].map(k=>{const x=document.createElement('button');x.dataset.k=k;if(k=='kthehu')x.className='kq';else{const a=document.createElement('b'),c=document.createElement('small');a.textContent=GJ[k][0];c.textContent=GJ[k][1];x.append(a,c)}x.onclick=()=>zgjedh(k);return x}));U.classList.add('dal');U.style.setProperty('--k','100%');butonat();U.hidden=false;
    if(!G.kshD){G.kshD=1;tip('Dil e merri gjërat. Kthehu para se të arrijnë zombitë!',6)}else if(kr)tip((ka('esati')?'Esati i njeh zombitë':'Vesa e njeh rrugën')+': 7 sekonda më shumë.',4);
    let prit=0,sk=0,hb=0,zene=null,fol=0,sh=0,bz=0;
    const mbar=await until(dt=>{
      if(st.mb)return'mbyll';if(!st.nis){prit+=dt;if(prit>14)st.nis=1}else st.t+=dt;const t=st.t,T_=st.T,k=cl(t/T_,0,1.2);U.style.setProperty('--k',Math.max(0,100-100*t/T_)+'%');U.classList.toggle('ngut',T_-t<6);U.classList.toggle('af',C.z<1.2&&C.z-P.z<4.2);if((sk-=dt)<0){sk=.2;butonat();S.loop('dread',.12+.20*cl(k,0,1),.5)}
      // ---- lojtari
      const s=R.find(x=>x.k==qel),kt=qel=='kthehu',tx=kt?0:s?s.x*.5:C.x,tz=kt?KZ:s?s.z+.98:C.z;
      if(st.mk){st.mk+=dt;st.v=0;if(st.mk>.40&&!st.s.m){st.s.m=1;st.s.t=0;merr(st.s.k)}if(st.mk>.86){st.mk=0;if(qel==st.s.k)qel=null;if(R.every(x=>x.m))qel='kthehu'}}
      else if(kt||s){const dx=tx-C.x,dz=tz-C.z,d=Math.hypot(dx,dz);if(!st.ec&&d>.1){st.ec=1;$('tip').classList.remove('on');if(!fol){fol=1;if(L.ins.length)talk(null,'ko1',{gap:0}).catch(()=>{})}}
        st.v=Math.min(kt?1.95:1.65,st.v+dt*5.5,Math.sqrt(9*d)+.12);const m=Math.min(d,st.v*dt);if(d>1e-4){C.x+=dx/d*m;C.z+=dz/d*m}st.h+=m;if(st.h/.72>st.k+1){st.k++;S.var('st',6,{g:.36,k:1,r:rnd(.92,1.08)})}
        if(d<.05){if(kt){st.ec=0;return R.every(x=>x.m)||st.t>0?'brenda':0}st.mk=.001;st.s=s}}
      else st.v=Math.max(0,st.v-dt*8);
      const ul=st.mk?Math.sin(Math.PI*cl(st.mk/.84,0,1)):0;st.ul+=(ul-st.ul)*(1-Math.exp(-dt*11));C.y=1.63-.60*st.ul-.026*Math.abs(Math.sin(st.h/.72*Math.PI))*cl(st.v/1.6,0,1);W.pitch=(innerWidth>innerHeight?-.80:-.72)*st.ul;
      // ---- sendet: shkëlqejnë pak; kur merren, vijnë kah lojtari
      for(const x of R){if(x.m){x.t+=dt;const g=x.g,u=cl(x.t/.34,0,1);if(!x.p0)x.p0=g.position.clone();nd.set(.10,-.34,-.42).applyQuaternion(W.c.quaternion).add(W.c.position);g.position.lerpVectors(x.p0,nd,u*u*(3-2*u));g.scale.setScalar(1-.45*u);x.sp.material.opacity=0;if(x.t>.42)g.visible=false}else x.sp.material.opacity=(.16+.12*Math.sin(W.t*3+x.z))*(qel==x.k?1.6:1)*(W.hf>.5?1:.6)}
      // ---- zombitë
      if(st.nis&&!bz){bz=1;zo(p,'gz',{g:1.3});W.flick=.4;sleep(.4).then(()=>W.flick=.13).catch(()=>{})}
      for(const a of A){const d=C.z-a.P.z,far=st.nis&&t>(a.dy?2.1:.9);if((a.nz-=dt)<0){a.nz=st.nis?rnd(.7,1.7)*(d<4?.6:1):rnd(1.6,3);zo(a.p,d<4?['hz','rz','hz','bz']:['gz','bz','gz','sz'],{g:(st.nis?1.15:.6)*(d<4?1.15:1)})}
        if(!far){a.v=0;continue}a.p.lookW=.8;const af=d<2.6,ng=t>T_,mx=a.dy?.86:1,v1=ng?a.b.v*.92:af?cl(a.b.v*.62,1.4,1.75)*st.nd:(.36+.44*Math.pow(k,1.2))*20/T_;a.v+=(v1*mx-a.v)*(1-Math.exp(-dt*(v1>a.v?2.6:4)));
        // i dyti rri pak prapa të parit
        const mz=a.dy?P.z-.9:C.z-.62;const ec=a.P.z<mz?a.v*dt:0;a.P.z+=Math.min(ec,Math.max(0,mz-a.P.z));a.P.x+=((a.dy?a.x*.8:C.x)-a.P.x)*dt*(d<4?1.2:.12);a.p.root.rotation.y+=(Math.atan2(Math.sin(-a.p.root.rotation.y),Math.cos(-a.p.root.rotation.y))+cl(Math.atan2(C.x-a.P.x,Math.max(.5,d)),-.4,.4))*Math.min(1,dt*3.2);
        if(a.v>1.25&&!a.b.low){if(!a.vr){a.vr=1;a.p.face={jaw:.85,browDown:.9,sneer:.8,upUp:.7,lowDown:.7};a.p.fcS=8;zo(a.p,'rz',{g:1.2})}a.p.play(a.b.c,.25,a.b.r*a.v/a.b.v)}else a.p.play(a.w.n,.35,Math.max(.15,a.v/a.w.v));
        a.sd+=a.v*dt;if(a.sd>.62){a.sd=0;L.step(a.p,a.v)}if(d<.98&&C.z<1.2)zene=a}
      if(zene)return'zene';if(C.z>1.15&&P.z>-1.05)return'brenda';W.tI=cl(10+(C.z-P.z)*5,16,34);
      const d1=C.z-P.z,rr=st.nis&&(d1<4||T_-t<6);if(rr&&(hb-=dt)<0){hb=d1<3?.62:.95;S.play('hb',{g:.9});buzz(18)}if(rr&&!sh&&C.z<.4){sh=1;W.flick=.34;if(kt||d1<4)talk(null,'ko3',{gap:0}).catch(()=>{})}
      return 0});
    U.hidden=true;U.replaceChildren();U.classList.remove('dal','ngut','af');W.pitch=0;const M3=R.every(x=>x.m),mor=st.marr;
    if(mbar=='zene'){hiq();for(const a of A)if(a!==zene)a.p.root.visible=false;L.cur=zene.p;S.loop('dread',0,2);await L.kill(zene.p,Z[zene.p.e.id].n+' të zuri në korridor.','korridori');return}
    C.set(0,1.63,KZ);hiq();
    if(mbar=='mbyll'){await L.doors(1,.9);S.muffle(1);S.loop('dread',0,2);if(q)q.root.visible=false;return}
    // brenda: dera mbyllet vetë; kush është afër arrin ta godasë
    const larg=C.z-P.z;if(larg>5.6){await L.doors(1,.85);S.muffle(1);zo(null,['gz','rz'],{g:.6});S.loop('dread',0,2)}
    else{if(q)sleep(1).then(()=>q.root.visible=false).catch(()=>{});await L.assault(p,b.v,Math.max(1,b.hits-1),b.n,false,larg>3.6);S.loop('dread',0,2)}
    if(M3)L.arrit('duar');if(!mor)tip('U ktheve pa asgjë.',3)}
  return{sende,hiq,kati,prek,zgjedh,get R(){return R},get st(){return st},get qel(){return qel}}}
