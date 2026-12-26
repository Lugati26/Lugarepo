// Drita e dorës: mbaje shtypur mbi trup dhe kërko shenja. Gjen kafshime e njolla në trup; sytë dhe fytyrën i shikon lojtari vetë.
import * as T from 'three';
import {NJOLLA,SIGN,VK,tekstK} from './rregulla.js';
const $=i=>document.getElementById(i),V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),cl=(x,a,b)=>x<a?a:x>b?b:x;
// ngjyrat: skaji, mesi, a skuqet lëkura përreth
const NG={gjak:[[.085,.006,.005],[.016,.0022,.002],1],miell:[[.58,.54,.47],[.46,.43,.38]],vaj:[[.011,.010,.009],[.005,.005,.005]],vere:[[.105,.006,.022],[.048,.003,.012]],djeg:[[.25,.075,.045],[.13,.03,.02],1],vrag:[[.34,.16,.13],[.22,.09,.075]],pis:[[.045,.035,.026],[.02,.016,.012]],fashe:[[.60,.58,.54],[.52,.50,.46]]};
export const PJESA={dora:'krah',para:'krah',menga:'krah',krahu:'krah',kofsha:'kemb',kerciri:'kemb',barku:'trup',qafa:'trup'};
// vendi i njollës: kocka dhe pika në hapësirën e saj, që shenja ta ndjekë lëvizjen
export function njolla(p,z,an,ng){
  const s=an?'R_':'L_',I=n=>p.sk.boneInverses[p.bones.indexOf(p.b[n])],E=n=>V().setFromMatrixPosition(I(n).clone().invert()),le=(a,b,t)=>E(a).lerp(E(b),t),g=p.mesh.body.geometry.attributes.position;let c,r,b;
  // sipërfaqja e përparme e trupit në lartësinë y
  const para=(x,y)=>{let m=-1;for(let i=0;i<g.count;i++)if(Math.abs(g.getX(i)-x)<.035&&Math.abs(g.getY(i)-y)<.035)m=Math.max(m,g.getZ(i));return m>-1?m:.1};
  if(z=='dora'){const h=E(s+'Hand');c=h.clone().addScaledVector(h.clone().sub(E(s+'Forearm')).normalize(),.06);r=.07;b=s+'Hand'}
  else if(z=='para'){c=le(s+'Forearm',s+'Hand',.6);r=.08;b=s+'Forearm'}else if(z=='menga'){c=le(s+'Forearm',s+'Hand',.55);r=.095;b=s+'Forearm'}else if(z=='krahu'){c=le(s+'UpperArm',s+'Forearm',.55);r=.09;b=s+'UpperArm'}
  else if(z=='barku'){c=V(an?-.10:.10,1.10,0);c.z=para(c.x,c.y)-.01;r=.085;b='Spine1'}
  else if(z=='kofsha'){c=le(s+'Thigh',s+'Calf',.42);c.z=para(c.x,c.y)-.01;r=.085;b=s+'Thigh'}else if(z=='kerciri'){c=le(s+'Calf',s+'Foot',.4);c.z=para(c.x,c.y)-.01;r=.075;b=s+'Calf'}
  else{c=p.sx=='f'?V(-.065,1.445,.045):V(-.075,1.515,.05);r=p.sx=='f'?.085:.09;b='Neck'}
  const u=p.inf,n=NG[ng]||NG.gjak;if(u.uBA){u.uBP.value.set(c.x,c.y,c.z,ng=='fashe'?r*.95:r);u.uBA.value.set(...n[0]);u.uBB.value.set(...n[1]);u.uBK.value.set(n[2]||0,1,ng=='fashe'?1:0,0)}
  p.nj={b:p.b[b],l:c.clone().applyMatrix4(I(b)),z,an:an?1:0}}
// opsionet e figurës sipas katit: F e fsheh kafshimin, H mund ta ketë një njollë të pafajshme
export const mkOps=e=>e.k=='F'?{mk:1,inf:[0,0,1,0]}:e.nj&&NJOLLA[e.id]?{mk:1}:null;
export const mkVendos=(p,e)=>{if(e.k=='F')njolla(p,e.vk,e.an,e.sh?'fashe':'gjak');else if(e.nj&&NJOLLA[e.id])njolla(p,NJOLLA[e.id][0],e.an,NJOLLA[e.id][1]);else if(e.k=='M'&&e.sg.includes('kafsh'))njolla(p,'qafa',0)};
export const mkTeksti=(e,ve)=>e.k=='F'?e.sh?'Plaga është e pastruar':tekstK(e.vk,e.id,ve):e.k=='M'?SIGN.kafsh[2]:NJOLLA[e.id][2];
export const mkKu=e=>e.k=='F'?VK[e.vk]:e.k=='M'?VK.qafa:VK[NJOLLA[e.id][0]];

export function drita(L){
  const{W,S,tip,buzz}=L,box=$('dr'),PJ=[...box.querySelectorAll('[data-p]')],o=V(),d=V(),v=V(),PT={koke:['Head'],trup:['Neck','Spine2','Spine1','Pelvis'],krahL:['L_UpperArm','L_Forearm','L_Hand'],krahR:['R_UpperArm','R_Forearm','R_Hand'],kembL:['L_Thigh','L_Calf','L_Foot'],kembR:['R_Thigh','R_Calf','R_Foot']};
  let p=null,sh=0,k={},gj={},t=0,tk=0,zb=0,dr=1,bv=-1,kv=-1;
  // këndi mes rrezes dhe një pike
  const kend=q=>{v.copy(q).sub(o);const l=v.length();return Math.acos(cl(v.dot(d)/l,-1,1))},q=V(),q2=V();
  const D={
    get p(){return p},get gjet(){return!!gj.nj},get shtypur(){return sh},
    // fillon kontrolli i një personi; dal: sa larg është nga lojtari
    nis(x,dal=2.28){p=x;k={};gj={};t=tk=zb=0;sh=0;W.insD=dal;box.classList.add('on');$('drt').textContent='';for(const e of PJ){e.style.opacity='';e.classList.remove('kq')}},
    ndal(){p=null;sh=0;W.insp=0;box.classList.remove('on')},
    shtyp(x){sh=x&&p?1:0;if(sh&&W.terr&&!W.torchOn)L.TR.drita(1);if(sh&&L.G.bat<=0&&!zb){zb=1;tip('Bateria u zbraz. Shikoje pa dritë.',3)}},
    // gjendja e baterisë dhe ndihmës së parë te këndi
    fresko(){const G=L.G,b=Math.ceil(G.bat??100);if(b!=bv){bv=b;$('btt').textContent=b+'%';$('btn').style.width=Math.max(0,b)+'%';$('bt').classList.toggle('low',b<25);$('bt').setAttribute('aria-label','Bateria '+b+'%')}if((G.kuti||0)!=kv){kv=G.kuti||0;$('kt').hidden=!kv;$('ktn').textContent=kv}},
    hap(dt){const G=L.G;if(!G.on)return;if(W.terr&&W.torchOn&&G.bat>0){G.bat=Math.max(0,G.bat-dt*.75*L.ve().bat*(L.ka('studenti')?.5:1));if(!G.bat)tip('Bateria u zbraz.',3)}const on=sh&&p&&!p.gone&&G.bat>0;W.insp=on?1:0;
      if(on){G.bat=Math.max(0,G.bat-dt*1.2*L.ve().bat*(L.ka('studenti')?.5:1));if(!G.bat){sh=0;S.play('click',{g:.6});tip('Bateria u zbraz.',3)}}
      // bateria e zbrazët: drita e zakonshme mbetet e dobët dhe dridhet
      dr+=((G.bat>0?1:(.42+.18*Math.sin(W.t*9)*Math.sin(W.t*3.1))*(W.terr?.55:1))-dr)*Math.min(1,dt*6);W.batK=dr;D.fresko();if(!on||(W.insK||0)<.6)return;
      o.copy(W.torch.position);d.copy(W.torch.target.position).sub(o).normalize();
      for(const n in PT){let m=9,a=null;for(const b of PT[n]){p.b[b].getWorldPosition(q);if(n=='koke')q.y+=.09;m=Math.min(m,kend(q));if(a)m=Math.min(m,kend(q2.copy(a).lerp(q,.5)));a=(a||V()).copy(q)}if(m<(n=='koke'?.075:.09)&&(k[n]||0)<1){k[n]=Math.min(1,(k[n]||0)+dt/.32);const e=PJ.find(e=>e.dataset.p==n);if(e&&!e.classList.contains('kq'))e.style.opacity=.16+.7*k[n]}
        if(n=='koke'&&p.e.k=='M'&&G.ve=='lehte'){tk=m<.075?tk+dt:0;const s=p.e.sg.find(s=>s!='kafsh');if(tk>.9&&s&&!gj.koke){gj.koke=1;gjeti('koke',SIGN[s][2])}}}
      if(p.nj&&!gj.nj){v.copy(p.nj.l).applyMatrix4(p.nj.b.matrixWorld);q.copy(v);t=kend(q)<.08?t+dt:Math.max(0,t-dt);if(t>.4){gj.nj=1;p.e.gjet=1;const j=PJESA[p.nj.z];gjeti(j=='trup'?j:j+(p.nj.an?'R':'L'),mkTeksti(p.e,G.ve))}}}};
  function gjeti(n,txt){const e=PJ.find(e=>e.dataset.p==n);if(e){e.classList.add('kq');e.style.opacity=1}S.play('hb',{g:1});buzz(35);$('drt').textContent=txt;if(p.e.k=='F'&&!p.e.sh)L.arrit('syri')}
  return D}
