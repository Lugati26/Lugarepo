// Strategi: shami e plotë vjollcë mbi kokë, me nyje e bishta prapa, dhe këmishë me vizatime
import * as T from 'three';
import {onBone} from './lugati.js';
export function strategi(p){
  const src=p.h.parts.filter(q=>q.k=='head'||q.k=='opacity').map(q=>q.g.attributes.position),geos=[],H=onBone(p,'Head'),V=(x,y,z)=>new T.Vector3(x,y,z);
  let top=-9,z0=9,z1=-9;for(const P of src)for(let i=0;i<P.count;i++)top=Math.max(top,P.getY(i));const y0=top-.083;
  {const P=src[0];for(let i=0;i<P.count;i++)if(Math.abs(P.getY(i)-y0)<.015){z0=Math.min(z0,P.getZ(i));z1=Math.max(z1,P.getZ(i))}}const zc=(z0+z1)/2,NA=96,NR=26,cy=y0-.03;
  // buza: mbi ballë, pak më poshtë mbi veshë e në qafë
  const edge=a=>{const c=Math.cos(a);return y0-.022+.010*Math.max(0,c)-.030*Math.max(0,-c)**1.5};
  // rrezja e kokës bashkë me flokët në çdo drejtim, që shamia të shtrihet fort mbi kokë
  const D=[];for(const P of src)for(let i=0;i<P.count;i++){const x=P.getX(i),y=P.getY(i)-cy,z=P.getZ(i)-zc,r=Math.hypot(x,y,z);if(y>-.05&&r>.05)D.push([x/r,y/r,z/r,r])}
  const E=[],G=[];for(let j=0;j<NA;j++){const a=j/NA*Math.PI*2,h=edge(a)-cy;E.push(Math.atan2(h,.092))}
  for(let k=0;k<=NR;k++){const r=[];for(let j=0;j<NA;j++){const a=j/NA*Math.PI*2,f=E[j]+(Math.PI/2-E[j])*k/NR,x=Math.sin(a)*Math.cos(f),y=Math.sin(f),z=Math.cos(a)*Math.cos(f);let m=0;for(const d of D)if(d[0]*x+d[1]*y+d[2]*z>.993&&d[3]>m)m=d[3];r.push(m||.095)}G.push(r)}
  for(let q=0;q<5;q++){const A=G.map(r=>[...r]);for(let k=0;k<=NR;k++)for(let j=0;j<NA;j++){const u=A[Math.max(0,k-1)][j],d=A[Math.min(NR,k+1)][j];G[k][j]=(A[k][j]*2+A[k][(j+1)%NA]+A[k][(j+NA-1)%NA]+u+d)/6}}{const m=G[NR].reduce((a,b)=>a+b)/NA;G[NR].fill(m)}
  // pëlhura: bordurë me harqe e lule, varg pikash, motive të rralla sipër
  const W=2048,Q=512,cv=document.createElement('canvas');cv.width=W;cv.height=Q;const c=cv.getContext('2d');c.fillStyle='#4b2170';c.fillRect(0,0,W,Q);for(let i=0;i<9000;i++){c.fillStyle=`rgba(${Math.random()<.5?'0,0,0':'230,190,255'},.05)`;c.fillRect(Math.random()*W,Math.random()*Q,1+Math.random()*9,1)}
  c.strokeStyle=c.fillStyle='#ddd0e6';c.lineCap='round';const Y=v=>Q-v*Q,dot=(x,y,r)=>{c.beginPath();c.arc(x,y,r,0,7);c.fill()};
  const drop=(x,y,s,r)=>{c.save();c.translate(x,y);c.rotate(r);c.lineWidth=3;c.beginPath();c.moveTo(0,-s);c.bezierCurveTo(s*.9,-s*.2,s*.7,s*.8,0,s*.8);c.bezierCurveTo(-s*.8,s*.8,-s*.6,-s*.1,0,-s);c.stroke();c.beginPath();c.ellipse(0,s*.25,s*.2,s*.3,0,0,7);c.fill();for(let k=0;k<11;k++){const q=.5+k*.53;dot(Math.sin(q)*s*1.05,-Math.cos(q)*s*1.05+s*.1,2.2)}c.restore()};
  for(const [v,w]of[[.02,5],[.42,3],[.5,3]]){c.lineWidth=w;c.beginPath();c.moveTo(0,Y(v));c.lineTo(W,Y(v));c.stroke()}for(let x=0;x<W;x+=16)dot(x+8,Y(.46),4.5);for(let x=0;x<W;x+=16)dot(x+8,Y(.055),3);
  for(let x=0;x<W;x+=128){c.lineWidth=6;c.beginPath();c.arc(x+64,Y(.07),50,Math.PI,0);c.stroke();c.lineWidth=2.5;c.beginPath();c.arc(x+64,Y(.07),39,Math.PI,0);c.stroke();for(let k=0;k<6;k++)dot(x+64+Math.cos(k*1.047)*13,Y(.12)+Math.sin(k*1.047)*13,5);dot(x+64,Y(.12),5);drop(x,Y(.29),34,x%256?.5:-.5);dot(x+64,Y(.31),6);dot(x+64,Y(.36),4)}
  for(let i=0;i<10;i++){const x=i*204.8+60;c.save();c.translate(x,Y(i%2?.6:.68));c.rotate(i*1.3);c.lineWidth=5;c.beginPath();c.ellipse(0,0,24,9,0,0,7);c.stroke();dot(0,0,4);c.restore()}
  const tx=new T.CanvasTexture(cv);tx.colorSpace=T.SRGBColorSpace;tx.wrapS=T.RepeatWrapping;tx.anisotropy=8;const m=new T.MeshStandardMaterial({map:tx,color:'#ffffff',roughness:.9,side:T.DoubleSide});p.mats.push(m);
  const add=(pos,uv,ix)=>{const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(pos,3));g.setAttribute('uv',new T.Float32BufferAttribute(uv,2));g.setIndex(ix);g.computeVertexNormals();geos.push(g);const x=new T.Mesh(g,m);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;H.add(x);return x};
  {const pos=[],uv=[],ix=[];for(let k=-1;k<=NR;k++)for(let j=0;j<=NA;j++){const a=j/NA*Math.PI*2,K=Math.max(0,k),t=K/NR,f=E[j%NA]+(Math.PI/2-E[j%NA])*t,back=Math.max(0,-Math.cos(a)),n=(1-t)*(.0012*back*Math.sin(t*22+Math.abs(a-Math.PI)*5)+.0007*Math.sin(a*9+t*13)),R=G[K][j%NA]+(k<0?-.004:.0038+n);pos.push(Math.sin(a)*Math.cos(f)*R,cy+Math.sin(f)*R,zc+Math.cos(a)*Math.cos(f)*R);uv.push(j/NA,t)}
    for(let k=0;k<=NR;k++)for(let j=0;j<NA;j++){const a=k*(NA+1)+j,b=a+NA+1;ix.push(a,a+1,b,b,a+1,b+1)}add(pos,uv,ix)}
  const fb=E[NA/2]+.06,zb=zc-Math.cos(fb)*G[1][NA/2]-.004,yb=cy+Math.sin(fb)*G[1][NA/2];{const g=new T.SphereGeometry(1,14,10);g.scale(.014,.012,.009);geos.push(g);const k=new T.Mesh(g,m);k.position.set(0,yb,zb-.003);k.castShadow=true;H.add(k)}
  for(const s of[-1,1]){const pos=[],uv=[],ix=[],M=10;for(let i=0;i<=M;i++){const t=i/M,w=.006+.013*t,o=V(s*(.006+.03*t),yb-.115*t,zb-.006-.016*Math.sin(t*2.6));for(const e of[-1,1]){pos.push(o.x+e*w*.9,o.y+e*s*w*.35,o.z+Math.sin(t*9+e)*.003);uv.push((e+1)*.03,t*.5)}if(i<M){const a=i*2;ix.push(a,a+1,a+2,a+2,a+1,a+3)}}add(pos,uv,ix)}
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone){geos.forEach(g=>g.dispose());tx.dispose();p.print?.dispose()}d0()};return p}
// vizatimet e këmishës: goditje furçe, hëna, rrufe, yje e sy, të trilluara për lojën
export function printTex(){
  const N=1024,cv=document.createElement('canvas');cv.width=cv.height=N;const c=cv.getContext('2d');c.fillStyle='#000';c.fillRect(0,0,N,N);c.strokeStyle=c.fillStyle='#fff';c.lineCap=c.lineJoin='round';let sd=7;const R=(a=1,b=0)=>b+(a-b)*((sd=(sd*16807)%2147483647)/2147483647);
  const L=(w,...q)=>{c.lineWidth=w;c.beginPath();q.forEach(([x,y],i)=>i?c.lineTo(x,y):c.moveTo(x,y));c.stroke()},M=[
    ()=>{for(let i=0;i<13;i++){const x=-60+i*10;L(R(9,3),[x+R(5),-R(55,25)],[x+R(8,-8),R(55,20)])}},
    ()=>{c.lineWidth=5;c.beginPath();c.arc(0,0,48,.5,5.4);c.stroke();c.beginPath();c.arc(18,-4,36,.75,5.2);c.stroke();for(let i=0;i<5;i++)L(3,[-42+i*4,-20+i*11],[-26+i*4,-16+i*11])},
    ()=>{c.beginPath();[[10,-65],[-32,8],[-4,8],[-16,65],[34,-14],[6,-14],[26,-65]].forEach(([x,y],i)=>i?c.lineTo(x,y):c.moveTo(x,y));c.closePath();c.fill()},
    ()=>{c.lineWidth=5;c.beginPath();c.moveTo(-58,0);c.quadraticCurveTo(0,-50,58,0);c.quadraticCurveTo(0,50,-58,0);c.stroke();c.beginPath();c.arc(0,0,17,0,7);c.fill();for(let i=-2;i<3;i++)L(4,[i*20,-34+Math.abs(i)*5],[i*27,-56+Math.abs(i)*7])},
    ()=>{for(let k=0;k<4;k++){const a=k*.785;L(6,[Math.cos(a)*46,Math.sin(a)*46],[-Math.cos(a)*46,-Math.sin(a)*46])}},
    ()=>{for(let k=0;k<4;k++){c.lineWidth=6;c.beginPath();for(let x=-60;x<=60;x+=6)c.lineTo(x,-36+k*24+Math.sin(x*.13+k)*8);c.stroke()}}];
  for(let y=0;y<5;y++)for(let x=0;x<5;x++){const X=x*204.8+102+R(24,-24),Y=y*204.8+102+R(24,-24),r=R(6.28),s=R(1.25,.95),f=M[(x*2+y*3+(x*y%2))%6],k0=sd;for(const dx of[-N,0,N])for(const dy of[-N,0,N]){if(Math.abs(X+dx-512)>640||Math.abs(Y+dy-512)>640)continue;sd=k0;c.save();c.translate(X+dx,Y+dy);c.rotate(r);c.scale(s,s);f();c.restore()}}
  c.fillStyle='#000';for(let i=0;i<2600;i++)c.fillRect(R(N),R(N),R(8,1),R(2.4,.6)); // si bojë e vjetruar
  const t=new T.CanvasTexture(cv);t.wrapS=t.wrapT=T.RepeatWrapping;t.anisotropy=8;return t}
// telefoni në vesh: pajisja ngjitet te koka, dora e gishtat e kapin; i=1 dora e djathtë
export function telefoni(p,i){
  const s=i?-1:1,pre=i?'R_':'L_',H=onBone(p,'Head'),P=p.h.parts.find(q=>q.k=='head').g.attributes.position,V=(x,y,z)=>new T.Vector3(x,y,z);
  let top=-9;for(let j=0;j<P.count;j++)top=Math.max(top,P.getY(j));let ear=V(0,0,0),mx=0;for(let j=0;j<P.count;j++){const y=P.getY(j),x=P.getX(j)*s;if(y<top-.08&&y>top-.17&&x>mx){mx=x;ear.set(P.getX(j),y,P.getZ(j))}}
  const bw=n=>p.sk.boneInverses[p.bones.indexOf(p.b[n])].clone().invert(),at=n=>V().setFromMatrixPosition(bw(n)),rot=n=>new T.Quaternion().setFromRotationMatrix(bw(n)),bas=(a,b)=>{const y=a.clone().normalize(),x=b.clone().addScaledVector(y,-b.dot(y)).normalize();return new T.Quaternion().setFromRotationMatrix(new T.Matrix4().makeBasis(x,y,V().crossVectors(x,y)))};
  // telefoni: nga veshi kah goja, pak i hapur nga faqja
  const g=new T.Group(),ax=V(s*-.10,.86,-.5).normalize(),out=V(s,0,0),c=ear.clone().addScaledVector(ax,-.054).addScaledVector(out,.010);g.position.copy(c);g.quaternion.copy(bas(ax,out));
  const mk=(w,h,d,r,m)=>{const q=new T.Shape(),a=w/2,b=h/2;q.moveTo(-a+r,-b);q.lineTo(a-r,-b);q.quadraticCurveTo(a,-b,a,-b+r);q.lineTo(a,b-r);q.quadraticCurveTo(a,b,a-r,b);q.lineTo(-a+r,b);q.quadraticCurveTo(-a,b,-a,b-r);q.lineTo(-a,-b+r);q.quadraticCurveTo(-a,-b,-a+r,-b);const e=new T.ExtrudeGeometry(q,{depth:d,bevelEnabled:true,bevelSize:.0012,bevelThickness:.0012,bevelSegments:2,curveSegments:6});e.translate(0,0,-d/2);e.rotateY(Math.PI/2);const x=new T.Mesh(e,m);x.castShadow=true;x.frustumCulled=false;return x};
  const body=new T.MeshStandardMaterial({color:'#17191d',roughness:.32,metalness:.6}),scr=new T.MeshStandardMaterial({color:'#000',emissive:'#7fa6d8',emissiveIntensity:.9}),gl=new T.MeshStandardMaterial({color:'#05060a',roughness:.08,metalness:.3});p.mats.push(body,scr,gl);
  g.add(mk(.071,.147,.0065,.010,body));const sc=mk(.065,.140,.0003,.008,scr);sc.position.x=-.0045;g.add(sc);const cam=mk(.026,.030,.0012,.006,body);cam.position.set(.0052,.052,.017);g.add(cam);for(const y of[-.006,.007]){const l=new T.Mesh(new T.CylinderGeometry(.0052,.0052,.0018,16),gl);l.rotation.z=Math.PI/2;l.position.set(.0072,.052+y,.017);g.add(l)}H.add(g);g.visible=false;
  // dora: pëllëmba kah faqja, gishtat lart e përpara rreth telefonit
  const hN=pre+'Hand',h0=at(hN),mid=at(pre+'Finger2').sub(h0),acr=at(pre+'Finger1').sub(at(pre+'Finger4')),nrm=V().crossVectors(mid,acr).multiplyScalar(i?1:-1);
  { // drejtimi i pëllëmbës: ana kah përkulen gishtat
    const t0=at(pre+'Finger0').sub(h0);if(nrm.dot(t0)<0)nrm.negate()}
  const f=V(s*-.05,.80,.60).normalize(),want=bas(f,V(-s,0,0)).multiply(bas(mid,nrm).invert()).multiply(rot(hN)),L=mid.length();
  const wr=c.clone().addScaledVector(out,.034).addScaledVector(f,-L*.86).addScaledVector(ax,-.012);
  const fg=[];for(let k=0;k<5;k++)for(const q of['','1','2']){const n=pre+'Finger'+k+q;if(p.b[n]){const b=p.b[n],par=b.parent.name;fg.push([b,rot(par).invert().multiply(rot(n)),k,q?+q:0,rot(par).invert()])}}
  const cur=V().crossVectors(mid,nrm).normalize(),hB=rot('Head').invert(),q1=new T.Quaternion(),q2=new T.Quaternion(),v=V(),W=V(),up=p.update.bind(p);let w=0,on=0,pole=V(s*.45,-1,.45);
  p.update=(dt,cam)=>{up(dt,cam);w=Math.min(1,Math.max(0,w+(on?dt:-dt)/.8));if(w<=0){g.visible=false;return}const e=w*w*(3-2*w);g.visible=w>.75;
    const hd=p.b.Head,hh=p.b[hN];hd.updateWorldMatrix(true,true);W.copy(wr).applyMatrix4(H.matrixWorld);p.pole=pole;p.ik(i,W,e);p.pole=null;
    hd.getWorldQuaternion(q1).multiply(hB).multiply(want);hh.parent.getWorldQuaternion(q2).invert();q2.multiply(q1);hh.quaternion.slerp(q2,e);
    for(const [b,q0,k,j,pi] of fg){const a=k?[.30,.62,.45][j]+(k-2)*.05:[.12,.2,.25][j];v.copy(cur).applyQuaternion(pi);q1.setFromAxisAngle(v,a).multiply(q0);b.quaternion.slerp(q1,e)}
    hh.updateMatrixWorld(true)};
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)g.traverse(x=>x.geometry?.dispose());d0()};
  return (v,s)=>{on=v;if(s)w=v}}
