// Qinani e Xhaviti: kapelat, duart me cigare e shkrepsë, flaka, tymi
import * as T from 'three';
import {onBone} from './lugati.js';
const V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),Q=()=>new T.Quaternion(),cl=(x,a,b)=>x<a?a:x>b?b:x,ss=(a,b,x)=>{x=cl((x-a)/(b-a),0,1);return x*x*(3-2*x)};
export const basis=(x,y)=>{y=y.clone().normalize();x=x.clone().addScaledVector(y,-x.dot(y)).normalize();return Q().setFromRotationMatrix(new T.Matrix4().makeBasis(x,y,V().crossVectors(x,y)))};
export const LEN=.082,RC=.0039; // cigarja: gjatësia, rrezja
const pas=(p,fn)=>{const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)fn();d0()}};
// ---- kapela: ndjek formën e kokës me flokët; o.lart sa del mbi kokë, o.kthim buza e kthyer, o.strehe streha përpara
export function kapela(p,o={}){
  const src=p.h.parts.filter(q=>q.k=='head'||q.k=='opacity').map(q=>q.g.attributes.position),H=onBone(p,'Head'),geos=[];let top=-9,z0=9,z1=-9;
  {const P=src[0];for(let i=0;i<P.count;i++)top=Math.max(top,P.getY(i));const y=top-.083;for(let i=0;i<P.count;i++)if(Math.abs(P.getY(i)-y)<.015){z0=Math.min(z0,P.getZ(i));z1=Math.max(z1,P.getZ(i))}}
  const y0=top-.083,zc=(z0+z1)/2,cy=y0-.03,NA=72,NR=24,D=[],eb=o.balli??0,ev=o.veshi??.030;
  for(const P of src)for(let i=0;i<P.count;i++){const x=P.getX(i),y=P.getY(i)-cy,z=P.getZ(i)-zc,r=Math.hypot(x,y,z);if(y>-.05&&r>.05&&r<.17)D.push([x/r,y/r,z/r,r])}
  const E=[];for(let j=0;j<NA;j++){const a=j/NA*Math.PI*2,c=Math.cos(a);E.push(Math.atan2(y0-.016+eb*Math.max(0,c)-ev*(1-Math.max(0,c))**1.4-cy,.092))}
  let G=[];for(let k=0;k<=NR;k++){const r=[];for(let j=0;j<NA;j++){const a=j/NA*Math.PI*2,f=E[j]+(Math.PI/2-E[j])*k/NR,x=Math.sin(a)*Math.cos(f),y=Math.sin(f),z=Math.cos(a)*Math.cos(f);let m=0;for(const d of D)if(d[0]*x+d[1]*y+d[2]*z>.990&&d[3]>m)m=d[3];r.push(m||.095)}G.push(r)}
  for(let q=0;q<6;q++){const A=G.map(r=>[...r]);G=A.map((r,k)=>r.map((v,j)=>(v*2+r[(j+1)%NA]+r[(j+NA-1)%NA]+A[Math.max(0,k-1)][j]+A[Math.min(NR,k+1)][j])/6))}{const m=G[NR].reduce((a,b)=>a+b)/NA;G[NR].fill(m)}
  const mat=x=>{const m=new T.MeshStandardMaterial({roughness:.95,side:T.DoubleSide,...x});p.mats.push(m);return m},add=(g,m)=>{geos.push(g);const x=new T.Mesh(g,m);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;H.add(x);return x};
  const pt=(j,t,ex)=>{const J=(j%NA+NA)%NA,j0=(J|0)%NA,j1=(j0+1)%NA,x=J-(J|0),a=J/NA*Math.PI*2,u=cl(t,0,1),e=E[j0]*(1-x)+E[j1]*x,f=e+(Math.PI/2-e)*u-(t<0?-t*.35:0),k=u*NR,i=Math.min(NR-1,k|0),w=k-i,g=q=>G[q][j0]*(1-x)+G[q][j1]*x,R=g(i)*(1-w)+g(i+1)*w+ex;return V(Math.sin(a)*Math.cos(f)*R,cy+Math.sin(f)*R,zc+Math.cos(a)*Math.cos(f)*R)};
  const cope=(n,rows,fn,m)=>{const pos=[],uv=[],ix=[];for(let k=0;k<rows;k++)for(let j=0;j<=n;j++){const v=fn(j*NA/n,k);pos.push(v.x,v.y,v.z);uv.push(j/n,k/(rows-1))}for(let k=0;k<rows-1;k++)for(let j=0;j<n;j++){const a=k*(n+1)+j,b=a+n+1;ix.push(a,a+1,b,b,a+1,b+1)}const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(pos,3));g.setAttribute('uv',new T.Float32BufferAttribute(uv,2));g.setIndex(ix);g.computeVertexNormals();
    {const N=g.attributes.normal;for(let k=0;k<rows;k++){const a=k*(n+1),b=a+n,x=N.getX(a)+N.getX(b),y=N.getY(a)+N.getY(b),z=N.getZ(a)+N.getZ(b),l=Math.hypot(x,y,z)||1;N.setXYZ(a,x/l,y/l,z/l);N.setXYZ(b,x/l,y/l,z/l)}}return add(g,m)};
  // thurja ose pëlhura: një teksturë e vogël relievi
  const cv=document.createElement('canvas');cv.width=cv.height=128;const c=cv.getContext('2d');c.fillStyle='#808080';c.fillRect(0,0,128,128);if(o.strehe){for(let y=0;y<128;y+=4)for(let x=0;x<128;x+=4){c.fillStyle=(x+y>>2)%2?'#a0a0a0':'#686868';c.fillRect(x,y,3,3)}}else for(let x=0;x<128;x+=16)for(let y=-8;y<136;y+=11)for(const s of[-1,1]){c.save();c.translate(x+8+s*3.6,y);c.rotate(s*.5);const g=c.createRadialGradient(0,0,0,0,0,6);g.addColorStop(0,'#f4f4f4');g.addColorStop(1,'#303030');c.fillStyle=g;c.beginPath();c.ellipse(0,0,3.1,6.6,0,0,7);c.fill();c.restore()}
  const bt=new T.CanvasTexture(cv);bt.wrapS=bt.wrapT=T.RepeatWrapping;bt.repeat.set(o.strehe?14:16,o.strehe?5:6);bt.anisotropy=4;
  if(!o.strehe){ // e thurur, me buzë të kthyer dhe pak të lirë lart prapa
    const m=mat({color:o.ngjyra||'#2f3d33',bumpMap:bt,bumpScale:3}),bz=bt.clone();bz.repeat.set(26,1);const m2=mat({color:o.buza||o.ngjyra||'#2f3d33',bumpMap:bz,bumpScale:4}),lirë=t=>.0044+.008*ss(.35,.95,t);pas(p,()=>bz.dispose());
    cope(NA,NR+1,(j,k)=>{const t=k/NR,v=pt(j,t,lirë(t)+.0009*Math.sin(j*1.3+t*17)*Math.sin(t*9)*ss(.2,.6,t));v.z-=.012*ss(.45,1,t);return v},m);
    const h=.30,L=[[-.03,.0026],[-.05,.0072],[-.02,.0098],[h*.5,.0106],[h*.92,.0098],[h,.0075],[h*.98,.0040]];cope(NA*2,L.length,(j,k)=>pt(j,L[k][0],L[k][1]+(k>1&&k<5?.0007*Math.cos(j*Math.PI*2*1):0)),m2);
  }else{ // kasketë e rrafshët: trupi i ulët mbi strehën e shkurtër
    const m=mat({color:o.ngjyra||'#4a4438',bumpMap:bt,bumpScale:1.2});
    cope(NA,NR+1,(j,k)=>{const t=k/NR,a=j/NA*Math.PI*2,v=pt(j,t,.0050+.0060*Math.sin(Math.PI*cl(t*1.6,0,1))+.003*ss(.6,1,t)),f=Math.max(0,Math.cos(a));v.z+=.016*f*ss(.04,.30,t)*(1-ss(.35,.95,t));v.y-=.005*f*ss(.15,.5,t)*(1-ss(.6,1,t));return v},m);
    cope(NA,4,(j,k)=>pt(j,[-.03,-.03,.10,.13][k],[.002,.0062,.0068,.004][k]),m);
    const n=22,pos=[],ix=[];for(const s of[0,1])for(let k=0;k<=5;k++)for(let i=0;i<=n;i++){const u=i/n*2-1,j=u*NA*.150,q=pt(j,.02,.005),L=.050*Math.sqrt(Math.max(0,1-u*u*.96))*k/5;pos.push(q.x*(1+.05*k/5),q.y-.012*(k/5)**1.5*(1-.5*u*u)+.006-.010*u*u*k/5-(s?.003:0),q.z+L)}
    const W=n+1;for(const s of[0,1])for(let k=0;k<5;k++)for(let i=0;i<n;i++){const a=s*6*W+k*W+i,b=a+W;s?ix.push(a,b,a+1,b,b+1,a+1):ix.push(a,a+1,b,b,a+1,b+1)}for(let i=0;i<n;i++){const a=5*W+i,b=a+6*W;ix.push(a,a+1,b,b,a+1,b+1)}
    const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(pos,3));g.setIndex(ix);g.computeVertexNormals();add(g,mat({color:o.ngjyra||'#4a4438'}))}
  pas(p,()=>{geos.forEach(g=>g.dispose());bt.dispose()});return p}
// ---- duart: secila shkon te një pozë (xhepi, kutia, goja…) ndërsa trupi lëviz vetë
// gishtat: [e para, e dyta, e treta nyje, anash, (gishti i madh: kthimi)]
const GI={cig:[[.10,.22,.25,.05,.30],[.16,.34,.22,0],[.24,.42,.28,0],[.50,.74,.46,0],[.62,.82,.48,-.01]],kuti:[[.05,.18,.22,.35,.55],[.42,.55,.35,.02],[.46,.60,.40,0],[.52,.66,.42,0],[.60,.70,.45,-.02]],
  shkr:[[-.08,.05,.42,.10,.42],[.92,1.18,.62,.02],[1.0,1.28,.70,0],[1.06,1.32,.72,0],[1.10,1.32,.75,-.02]],marr:[[.25,.35,.30,.30,.55],[.55,.60,.25,.03],[.62,.66,.32,0],[.72,.74,.40,0],[.80,.78,.42,0]],xhep:[[.1,.1,.1,0,0],[.12,.16,.1,0],[.12,.18,.1,0],[.14,.2,.1,0],[.16,.2,.1,0]],
  kup:[[.10,.20,.20,.05,.35],[.26,.34,.22,.02],[.28,.36,.24,0],[.30,.38,.26,0],[.34,.40,.28,-.03]],gisht:[[.42,.62,.50,.10,.70],[.02,.07,.05,.02],[1.12,1.38,.80,0],[1.18,1.42,.80,0],[1.22,1.42,.80,-.02]],kapje:[[0,.10,.10,0,.15],[.12,1.18,.42,.03],[.14,1.26,.44,0],[.16,1.26,.44,0],[.18,1.20,.42,-.03]],kthetra:[[-.10,.25,.30,.10,.25],[.18,.62,.40,.05],[.22,.70,.42,0],[.26,.72,.42,-.02],[.30,.70,.40,-.05]],
  qete:[[.08,.18,.20,.02,.22],[.20,.32,.20,.01],[.26,.38,.24,0],[.32,.42,.27,0],[.38,.44,.28,-.01]]};
export function duart(p){
  const at=n=>V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b[n])].clone().invert()),rot=n=>Q().setFromRotationMatrix(p.sk.boneInverses[p.bones.indexOf(p.b[n])].clone().invert()),B=p.b;
  const m4=new T.Matrix4(),q1=Q(),q2=Q(),q3=Q(),rq=Q(),A=V(),D=V(),PL=V(),el=V(),hw=V(),ud=V(),fd=V();
  const mk=i=>{const s=i?-1:1,pre=i?'R_':'L_',hN=pre+'Hand',h0=at(hN),kn=at(pre+'Finger2'),f=kn.clone().sub(h0).normalize(),t=at(pre+'Finger1').sub(at(pre+'Finger4'));t.addScaledVector(f,-t.dot(f)).normalize();const n=i?V().crossVectors(t,f):V().crossVectors(f,t);
    const HB=rot(hN),fr=basis(n,f).invert().multiply(HB),FG=[0,1,2,3,4].map(k=>{const N=[0,1,2].map(j=>pre+'Finger'+k+(j||'')),P=N.map(at);P.push(P[2].clone().add(P[2].clone().sub(P[1]).multiplyScalar(k?.95:1)));const d=P[2].clone().sub(P[1]).normalize(),d0=P[1].clone().sub(P[0]).normalize(),ax=k?V().crossVectors(d,n).normalize():V().crossVectors(d0,at(pre+'Finger1').sub(P[0]).addScaledVector(n,.03)).normalize();return{k,N,P,ax,B:N.map(rot)}});
    // gishtat për një pozë: rrotullimet dhe nyjet në hapësirën e trupit
    const fk=(F,a)=>{const R=[Q(),Q(),Q()],J=[F.P[0].clone(),V(),V(),V()];R[0].setFromAxisAngle(n,(a[3]||0)*(F.k?s:1));if(!F.k)R[0].multiply(q1.setFromAxisAngle(f,a[4]*s));R[0].multiply(q1.setFromAxisAngle(F.ax,a[0]));R[1].copy(R[0]).multiply(q1.setFromAxisAngle(F.ax,a[1]));R[2].copy(R[1]).multiply(q1.setFromAxisAngle(F.ax,a[2]));for(let j=0;j<3;j++)J[j+1].copy(F.P[j+1]).sub(F.P[j]).applyQuaternion(R[j]).add(J[j]);return{R,J}};
    // cigarja mes gishtit tregues e të mesit: gishtat hapen aq sa e zënë pa e shpuar
    const cg=GI.cig.map(a=>[...a]);let c1,c2;for(let k=0;k<14;k++){const a=fk(FG[1],cg[1]),b=fk(FG[2],cg[2]);c1=a.J[1].clone().lerp(a.J[2],.80);c2=b.J[1].clone().lerp(b.J[2],.62);const e=a.J[2].clone().sub(a.J[1]).normalize(),g=c2.clone().sub(c1);g.addScaledVector(e,-g.dot(e));const w=g.length()-.0236;if(Math.abs(w)<.0003)break;cg[1][3]-=w*7;cg[2][3]+=w*7;if(k==13)break}
    const fa=fk(FG[1],cg[1]),ed=fa.J[2].clone().sub(fa.J[1]).normalize(),gC=c1.clone().add(c2).multiplyScalar(.5),gA=n.clone().applyQuaternion(fa.R[1]);gA.addScaledVector(ed,-gA.dot(ed)).normalize(); // gA: kah filtri (ana e pëllëmbës)
    const pv=GI.marr.map(a=>[...a]),maj=()=>{const a=fk(FG[0],pv[0]).J,b=fk(FG[1],pv[1]).J;return[a[2].clone().lerp(a[3],.72),b[2].clone().lerp(b[3],.72),a[3].clone().sub(a[2]).normalize(),b[3].clone().sub(b[2]).normalize()]},gabim=()=>{const[a,b,u,v]=maj(),d=a.clone().sub(b),l=d.length();let e=((l-.0225)/.004)**2+(d.dot(t)/l)**2*3+(u.dot(v)-.45)**2*.6;[[0,0],[0,1],[0,3],[0,4],[1,0],[1,1],[1,2]].forEach(([k,j])=>e+=(pv[k][j]-GI.marr[k][j])**2*1.2);return e};
    {let e=gabim();for(let sp=.16;sp>.004;sp*=.6)for(let q=0;q<5;q++)for(const[k,j]of[[0,0],[0,1],[0,3],[0,4],[1,0],[1,1],[1,2]])for(const z of[-sp,sp]){pv[k][j]+=z;const n_=gabim();n_<e?e=n_:pv[k][j]-=z}}
    const pinch=(()=>{const[a,b]=maj();return a.add(b).multiplyScalar(.5)})(),pal=h0.clone().lerp(kn,.80).addScaledVector(n,.012),kut=(()=>{const L=[1,2,3].map(k=>fk(FG[k],GI.kuti[k]).J[2]);return L.reduce((a,b)=>a.add(b),V()).multiplyScalar(1/3).addScaledVector(n,.022)})(),shk=(()=>{const L=[1,2,3].map(k=>fk(FG[k],GI.shkr[k]).J[1]);return L.reduce((a,b)=>a.add(b),V()).multiplyScalar(1/3).addScaledVector(n,.016).addScaledVector(f,-.012)})();
    // dora rrafsh në derë: çdo nyje drejtohet në rrafshin e pëllëmbës, gishtat pak të hapur
    const nd=n.clone().addScaledVector(f,.14).normalize(),rr=FG.map(F=>{const b=[0,1,2].map(j=>{const e=F.P[j+1].clone().sub(F.P[j]).normalize();return Math.asin(cl(e.dot(nd),-1,1))});return F.k?[.05-b[0],b[0]-b[1]-.02,b[1]-b[2]-.01,[0,.10,.02,-.07,-.17][F.k]]:[-.12,-.05,-.05,.20,-.10]});
    // gishti i madh: në të njëjtin rrafsh me të tjerët dhe i hapur anash, që të mos futet në derë
    {const hf=[1,2,3].reduce((a,k)=>a+fk(FG[k],rr[k]).J[2].dot(nd),0)/3,a0=[...rr[0]],er=()=>{const J=fk(FG[0],rr[0]).J,d=J[3].clone().sub(J[1]).normalize();let e=((J[1].dot(nd)-hf)/.010)**2*.5+((J[2].dot(nd)-hf)/.004)**2+((J[3].dot(nd)-hf)/.004)**2+(Math.atan2(d.dot(t),d.dot(f))-.80)**2*6;a0.forEach((x,j)=>e+=(rr[0][j]-x)**2*.5);return e};let e=er();for(let sp=.3;sp>.004;sp*=.65)for(let q=0;q<5;q++)for(let j=0;j<5;j++)for(const z of[-sp,sp]){const v0=rr[0][j];rr[0][j]=cl(v0+z,-.9,.9);const m=er();m<e?e=m:rr[0][j]=v0}}
    const nyje=(()=>{const L=[1,2,3,4].map(k=>fk(FG[k],GI.kapje[k]).J[1]);return L.reduce((a,b)=>a.add(b),V()).multiplyScalar(.25)})();
    const U=B[pre+'UpperArm'],F_=B[pre+'Forearm'],Hb=B[hN],u0=at(pre+'UpperArm'),e0=at(pre+'Forearm'),L1=u0.distanceTo(e0),L2=e0.distanceTo(h0),ub=e0.clone().sub(u0).normalize(),fb=h0.clone().sub(e0).normalize(),hb=V().crossVectors(ub,fb);if(hb.length()<.04)hb.crossVectors(ub,V(0,0,1));hb.normalize();
    const bU=basis(hb,ub).invert().multiply(rot(pre+'UpperArm')),bF=basis(hb,fb).invert().multiply(rot(pre+'Forearm')),relH=rot(pre+'Forearm').invert().multiply(HB),HI=HB.clone().invert();
    const setW=(b,q,w)=>{b.parent.getWorldQuaternion(q3).invert().multiply(q);b.quaternion.slerp(q3,w);b.updateMatrixWorld(true)};
    const Cl=B[pre+'Clavicle'],krahu=(W,q,pole,w)=>{const sc=p.root.scale.x,l1=L1*sc,l2=L2*sc;U.getWorldPosition(A);if(Cl){const r=ss(.74,1.02,A.distanceTo(W)/(l1+l2))*.30*w;if(r>.002){Cl.getWorldPosition(PL);ud.copy(A).sub(PL).normalize();fd.copy(W).sub(PL).normalize();hw.crossVectors(ud,fd);if(hw.length()>.05){q1.setFromAxisAngle(hw.normalize(),Math.min(r,ud.angleTo(fd)));Cl.getWorldQuaternion(q2);setW(Cl,q2.premultiply(q1).clone(),1);U.getWorldPosition(A)}}}D.copy(W).sub(A);const d=cl(D.length(),.10,(l1+l2)*.992);D.normalize();PL.copy(pole).addScaledVector(D,-pole.dot(D)).normalize();const ca=cl((l1*l1+d*d-l2*l2)/(2*l1*d),-1,1);el.copy(D).multiplyScalar(l1*ca).addScaledVector(PL,l1*Math.sqrt(1-ca*ca));ud.copy(el).normalize();fd.copy(D).multiplyScalar(d).sub(el).normalize();hw.crossVectors(ud,fd).normalize();
      const uq=basis(hw,ud).multiply(bU),fq=basis(hw,fd).multiply(bF);q1.copy(fq).multiply(relH).invert().premultiply(q);const k=q1.x*fd.x+q1.y*fd.y+q1.z*fd.z;let an=2*Math.atan2(k,q1.w);if(an>Math.PI)an-=2*Math.PI;if(an<-Math.PI)an+=2*Math.PI;
      fq.premultiply(q2.setFromAxisAngle(fd,an*.62));uq.premultiply(q2.setFromAxisAngle(ud,an*.10));setW(U,uq,w);setW(F_,fq,w);setW(Hb,q,w)};
    const grup=onBone(p,hN);
    // gjendja: nga poza e vjetër (e ngrirë në hapësirën e trupit) te e reja
    const h={i,s,n,f,t,h0,HB,grup,gC,gA,pinch,pal,nyje,u0,kut,shk,fk,FG,GI:{...GI,cig:cg,marr:pv,rrafsh:rr},k:null,u:1,du:.4,w:0,w0:0,w1:0,P:V(),q:Q(),pole:V(0,-1,0),Pf:V(),qf:Q(),pf:V(0,-1,0),fg:null,ff:null,gw:0,gw0:0,ark:0};
    // poza: {b kocka ose null (rrënja), c vendi, F kah gishtat, N kah pëllëmba, pole bërryli, g pika e dorës që bie te c, fg gishtat, wp() vend në botë}
    h.shko=(k,du=.45,ark=0)=>{h.Pf.copy(h.P);h.qf.copy(h.q);h.pf.copy(h.pole);h.w0=h.w;h.k=k;h.w1=k&&!k.vetGishtat?1:0;h.u=0;h.du=du;h.ark=ark;h.ff=h.cur;h.gw0=h.gw;h.fg=k&&k.fg||null};h.cur=GI.xhep;
    h.hap=dt=>{h.u=Math.min(1,h.u+dt/h.du);const u=ss(0,1,h.u);h.w=h.w0+(h.w1-h.w0)*u;h.gw=h.gw0+((h.fg?1:0)-h.gw0)*u;p.root.getWorldQuaternion(rq);
      const T_=h.fg?h.GI[h.fg]:h.ff||h.cur,from=h.ff||T_;h.cur=T_.map((a,k)=>a.map((x,j)=>from[k][j]+(x-from[k][j])*u));
      if(h.w>.001){let P=null,q=null,pl=null;if(h.k&&h.k.c){const k=h.k,b=k.b?B[k.b]:null,Bq=b?q2.setFromRotationMatrix(m4.multiplyMatrices(b.matrixWorld,p.sk.boneInverses[p.bones.indexOf(b)])).clone():rq.clone();const F=k.F.clone().applyQuaternion(Bq),N=k.N.clone().applyQuaternion(Bq);q=basis(N,F).multiply(fr);
          const c=k.wp?k.wp().clone():b?k.c.clone().applyMatrix4(m4):k.c.clone().applyMatrix4(p.root.matrixWorld),g=(k.g?h[k.g]:h0).clone().sub(h0).multiplyScalar(p.root.scale.x).applyQuaternion(q1.copy(HB).invert()).applyQuaternion(q);P=c.sub(g);pl=k.pole.clone().applyQuaternion(rq);
          // në hapësirën e rrënjës, që poza e vjetër të udhëtojë me trupin
          p.root.worldToLocal(P);q=rq.clone().invert().multiply(q);pl.applyQuaternion(q1.copy(rq).invert())}
        if(P){if(h.w0>.02){h.P.lerpVectors(h.Pf,P,u);h.q.slerpQuaternions(h.qf,q,u);h.pole.lerpVectors(h.pf,pl,u)}else{h.P.copy(P);h.q.copy(q);h.pole.copy(pl)}if(h.ark){const z=Math.sin(Math.PI*u)*h.ark;h.P.x+=h.s*z*.4;h.P.z+=z}}
        krahu(p.root.localToWorld(h.P.clone()),rq.clone().multiply(h.q),h.pole.clone().applyQuaternion(rq),h.w)}
      const gw=h.gw*(1-(p.telW?.[i]||0));if(gw>.001)for(const F of FG){const c_=h.cur[F.k],z=.020*Math.sin(p.t*.9+F.k*1.7+i*2)*(h.fg=='qete'?1:.35),{R}=fk(F,[c_[0]+z,c_[1]+z,c_[2],c_[3],c_[4]]);for(let j=0;j<3;j++){const bn=B[F.N[j]],l=(j?R[j-1].clone().multiply(F.B[j-1]):HB.clone()).invert().multiply(R[j]).multiply(F.B[j]);bn.quaternion.slerp(l,gw)}}
      Hb.updateMatrixWorld(true)};
    h.grip=k=>grup.localToWorld(h[k].clone());return h};
  const d=[mk(0),mk(1)],up=p.update.bind(p);d.para=[];d.pas=[];d.mes=[];p.update=(dt,c)=>{for(const f of d.para)f(dt);up(dt,c);p.root.updateMatrixWorld(true);for(const f of d.mes)f(dt);d[0].hap(dt);d[1].hap(dt);p.root.updateMatrixWorld(true);for(const f of d.pas)f(dt)};p.duar=d;return d}
// ---- duart e tjera të lojës: kush e mban derën, zombi që e kap, gishti i Esatit
const QETE={vetGishtat:1,fg:'qete'},buza=W=>(1-W.shut)*.62+W.gap*(.5+.5*W.shut);
// të dy pëllëmbët rrafsh në fletën e derës; ndjekin fletën kur mbyllet, kur gropohet e kur dridhet
export function mbajtja(p,W){const d=p.duar||duart(p),P=d.map(h=>({c:V(),F:V(h.s*.16,1,.14).normalize(),N:V(0,0,1),pole:V(h.s*.42,-1,-.15),g:'pal',fg:'rrafsh',w:V()}));let s=1,dt=0;const L=[.03*(Math.random()-.5),.03*(Math.random()-.5)]; // secili i vë duart pak ndryshe
  P.forEach((k,i)=>k.wp=()=>{const mb=i==(s>0?0:1),e=buza(W),a=Math.max(.25,Math.min(.38,e+.10)),x=s*(mb?a:Math.min(.57,a+.31)),y=(d[i].u0.y-(mb?.13:.05)+L[i])*p.root.scale.x,z=W.faqja(x,y)+.010;
    if(!k.n){k.n=1;return k.w.set(x,y,z)}k.w.y=y;k.w.x+=(x-k.w.x)*(1-Math.exp(-dt*20));k.w.z+=(z-k.w.z)*(1-Math.exp(-dt*(z>k.w.z?70:16)));return k.w});
  // kush pi cigare e lë në gojë sa e mban derën, pastaj e merr prapë në dorë
  const pr=[],pas=(u,f)=>pr.push([u,f]),C=()=>p.shoket&&p.shoket.B==d&&p.shoket.cig.visible?p.shoket:null;d.para.push(t=>{dt=t;for(let i=pr.length;i--;)if((pr[i][0]-=t)<=0)pr.splice(i,1)[0][1]()});let on=0;
  return{ngjit(s_,u=.38){s=s_;on=1;P[0].n=P[1].n=0;const c=C();d[0].shko(P[0],u);if(c){d[1].shko(c.P.goja,.34);pas(.36,()=>{c.nëGojë();on&&d[1].shko(P[1],u)})}else d[1].shko(P[1],u+.07)},
    lesho(u=.55){on=0;const c=C();d[0].shko(QETE,u);if(c){d[1].shko(c.P.goja,.45);pas(.47,()=>{if(on)return;c.nëDorë();d[1].shko(c.P.lir,.6)})}else d[1].shko(QETE,u)}}}
// zombi: gishtat rreth buzës së fletëve kur e hap derën, ose një dorë që kërkon nëpër të çarë
export function kapja(p,W){const d=p.duar||duart(p);let y=1.3,yT=1.3,t=0,on=0;const pr=[],pas=(u,f)=>pr.push([u,f]);
  d.para.push(dt=>{t+=dt;y+=(yT-y)*(1-Math.exp(-dt*7));for(let i=pr.length;i--;)if((pr[i][0]-=dt)<=0)pr.splice(i,1)[0][1]()});
  const K=d.map(h=>({c:V(),F:n1(h.s*.10,.06,1),N:V(h.s,0,0),pole:V(h.s*.9,.25,-.35),g:'nyje',fg:'kapje',w:V(),wp(){return this.w.set(h.s*(buza(W)-.013),y+(h.i?.07:0)+.012*Math.sin(t*(h.i?8:9)),-.050)}})),
    G={c:V(),F:n1(.05,-.10,1),N:n1(1,.05,0),pole:V(-.6,-.7,-.2),g:'pal',fg:'kthetra',w:V(),wp(){const o=2*W.gap,k=cl((o-.05)/.09,0,1);return this.w.set(Math.min(0,-o/2+.034),y+.07*Math.sin(t*2.1)+.02*Math.sin(t*5.3),-.085+.17*k+.025*Math.sin(t*3.7))}},
    G0={...G,fg:'xhep',wp(){return this.w.set(Math.min(0,-W.gap+.034),y,-.25)}}; // para se të hyjë: dora e drejtë, para vrimës
  return{kap(Y){y=yT=Y;d.forEach((h,i)=>h.shko(K[i],.22))},fut(Y){yT=Y;if(on)return;on=1;y=Y;d[1].shko(G0,.18);pas(.20,()=>on&&d[1].shko(G,.26))},lesho(u=.25){if(on){on=0;d[1].shko(G0,.20);pas(.21,()=>on||d[1].shko(null,.2));d[0].k&&d[0].shko(null,u)}else d.forEach(h=>h.k&&h.shko(null,u))}}}
// "mos em shti me sha": gishti tregues lart, dora e tundet përpara
export function qortimi(p){const d=p.duar||duart(p),R=d[1];let t=0;const y=R.u0.y,G={c:V(-.12,y-.03,.33),F:V(0,1,0),N:n1(.93,-.05,.36),pole:V(-.55,-.85,-.1),fg:'gisht'};d.para.push(dt=>{t+=dt;if(R.k!=G)return;const a=Math.sin(t*15.5),f=.42+.26*a;G.F.set(.10,Math.cos(f),Math.sin(f));G.c.set(-.12+.008*a,y-.03-.012*a,.33+.028*a)});
  return{ngrit(){t=0;R.shko(G,.26,.03);d[0].shko(QETE,.3)},ul(){d.forEach(h=>h.shko(QETE,.4))}}}
// Cima tregon: dora e djathtë ngrihet para trupit dhe lëviz me fjalët, sa herë pushon ulet pak
export function tregimi(p){const d=p.duar||duart(p),R=d[1];let t=0,k=0,kT=0,on=0;const y=R.u0.y,G={c:V(-.20,y-.34,.27),F:n1(.42,.30,.86),N:n1(.52,.82,-.10),pole:V(-.75,-.70,-.25),fg:'kup'};d.para.push(dt=>{t+=dt;k+=(kT-k)*(1-Math.exp(-dt*7));if(R.k!=G)return;const a=Math.sin(t*5.1)*.6+Math.sin(t*8.3+1)*.4;G.c.set(-.20-.045*a*k,y-.36+.05*k+.040*Math.sin(t*6.4)*k,.26+.045*k+.02*a*k);G.F.set(.42-.22*a*k,.30+.22*Math.sin(t*6.4+.6)*k,.86).normalize()});
  return{nis(){t=0;on=1;R.shko(G,.7);d[0].shko(QETE,.5)},fol(x){kT=x?1:0},ul(){if(!on)return;on=0;kT=0;d.forEach(h=>h.shko(QETE,.6))}}}
// ---- vendi i gojës: vija mes buzëve, pak në cep
export function goja(p,s=1){const P=p.h.parts.find(q=>q.k=='head').g.attributes.position;let nz=-9,ny=0;for(let i=0;i<P.count;i++)if(Math.abs(P.getX(i))<.02&&P.getY(i)>1.4&&P.getZ(i)>nz){nz=P.getZ(i);ny=P.getY(i)}
  const pr=[];for(let y=ny-.060;y<ny-.020;y+=.002){let z=-9;for(let i=0;i<P.count;i++)if(Math.abs(P.getX(i)-s*.010)<.007&&Math.abs(P.getY(i)-y)<.0022)z=Math.max(z,P.getZ(i));pr.push([y,z])}
  let b=null,bd=-1;for(let i=2;i<pr.length-2;i++){const u=Math.max(...pr.slice(Math.max(0,i-5),i).map(q=>q[1])),d=Math.max(...pr.slice(i+1,i+6).map(q=>q[1])),k=Math.min(u,d)-pr[i][1];if(pr[i][1]>-1&&k>bd){bd=k;b=pr[i]}}
  const z=Math.max(...pr.filter(q=>b&&Math.abs(q[0]-b[0])<.008).map(q=>q[1]));return V(s*.010,b?b[0]:ny-.038,(b?z:nz-.02)-.004)}
// ---- sendet
export function cigarja(p){const g=new T.Group(),G=[],M=[],m=(o)=>{const x=new T.MeshStandardMaterial(o);M.push(x);return x},cy=(r,l,x,mt)=>{const q=new T.CylinderGeometry(r,r,l,14);q.rotateZ(Math.PI/2);q.translate(x,0,0);G.push(q);const e=new T.Mesh(q,mt);e.castShadow=true;e.frustumCulled=false;g.add(e);return e};
  // x: 0 te maja e filtrit, LEN te thëngjilli
  cy(RC,.024,.012,m({color:'#b9783c',roughness:.8}));const tr=cy(RC*.98,LEN-.024,.024+(LEN-.024)/2,m({color:'#d9d6cd',roughness:.9})),hi=cy(RC*.90,.005,LEN+.0022,m({color:'#5d5a57',roughness:1})),th=cy(RC*.93,.0026,LEN-.0002,m({color:'#160603',emissive:'#ff3d08',emissiveIntensity:0,roughness:1}));hi.visible=false;
  g.th=th.material;g.hiri=hi;g.liro=()=>{g.removeFromParent();G.forEach(q=>q.dispose());M.forEach(q=>q.dispose())};return g}
export function kutia(p){const g=new T.Group(),bx=(a,b,c,x,y,z,o)=>{const q=new T.BoxGeometry(a,b,c),m=new T.MeshStandardMaterial(o),e=new T.Mesh(q,m);e.position.set(x,y,z);e.castShadow=true;e.frustumCulled=false;p.mats.push(m);g.add(e);pas(p,()=>q.dispose());return e};
  // y lart: kapaku i hapur, tri cigare dalin pak
  bx(.022,.066,.055,0,-.010,0,{color:'#e4e1d8',roughness:.55});bx(.0225,.026,.0555,0,-.020,0,{color:'#8e1f22',roughness:.5});bx(.022,.004,.055,-.017,.034,0,{color:'#e4e1d8',roughness:.55}).rotation.z=.9;for(const[z,h]of[[-.016,.004],[-.002,.016],[.014,.006]])bx(.0078,.02,.0078,.002,.022+h,z,{color:'#b9783c',roughness:.8});return g}
export function shkrepsa(p){const g=new T.Group(),mk=(q,o,y,z=0)=>{const m=new T.MeshStandardMaterial(o),e=new T.Mesh(q,m);e.position.set(0,y,z);e.castShadow=true;e.frustumCulled=false;p.mats.push(m);g.add(e);pas(p,()=>q.dispose());return e};
  const b=new T.CylinderGeometry(.0105,.0105,.056,18);b.scale(1,1,.62);mk(b,{color:'#b3341f',roughness:.25,transparent:true,opacity:.92},0);const k=new T.CylinderGeometry(.0088,.0100,.014,16);k.scale(1,1,.62);mk(k,{color:'#c9ccd0',roughness:.25,metalness:.9},.035);const r=new T.CylinderGeometry(.0034,.0034,.008,12);r.rotateX(Math.PI/2);mk(r,{color:'#6e7074',roughness:.5,metalness:.8},.0425,0);g.maja=V(0,.044,0);return g}
// ---- flaka dhe tymi: katrorë që shikojnë gjithmonë nga kamera, një vizatim i vetëm secila
export function flakaTymi(sk){
  const N=26,pos=new Float32Array(N*12),uv=new Float32Array(N*8),al=new Float32Array(N*4),sd=new Float32Array(N*4),ix=[];for(let i=0;i<N;i++){uv.set([0,0,1,0,1,1,0,1],i*8);ix.push(i*4,i*4+1,i*4+2,i*4,i*4+2,i*4+3);sd.fill(Math.random()*9,i*4,i*4+4)}
  const g=new T.BufferGeometry();g.setAttribute('position',new T.BufferAttribute(pos,3));g.setAttribute('uv',new T.BufferAttribute(uv,2));g.setAttribute('al',new T.BufferAttribute(al,1));g.setAttribute('sd',new T.BufferAttribute(sd,1));g.setIndex(ix);
  const NZ='float h(vec2 p){p=fract(p*vec2(127.1,311.7));p+=dot(p,p+34.5);return fract(p.x*p.y);}float n(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h(i),h(i+vec2(1,0)),f.x),mix(h(i+vec2(0,1)),h(i+vec2(1,1)),f.x),f.y);}';
  const mS=new T.ShaderMaterial({transparent:true,depthWrite:false,uniforms:{c:{value:new T.Color(.20,.21,.22)}},vertexShader:'attribute float al,sd;varying float a,s;varying vec2 u;void main(){a=al;s=sd;u=uv;gl_Position=projectionMatrix*viewMatrix*vec4(position,1.);}',fragmentShader:NZ+'uniform vec3 c;varying float a,s;varying vec2 u;void main(){vec2 q=u*2.-1.;float r=dot(q,q),k=n(u*3.2+s*7.)*.6+n(u*7.+s*3.)*.4;float e=a*smoothstep(1.,.05,r)*smoothstep(.12,.75,k+.25*(1.-r));if(e<.003)discard;gl_FragColor=vec4(c,e);}'});
  const S=new T.Mesh(g,mS);S.frustumCulled=false;S.renderOrder=6;sk.add(S);
  const fg=new T.PlaneGeometry(1,1);fg.translate(0,.5,0);const mF=new T.ShaderMaterial({transparent:true,depthWrite:false,blending:T.AdditiveBlending,uniforms:{t:{value:0},k:{value:0}},vertexShader:'varying vec2 u;void main(){u=uv;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}',fragmentShader:'uniform float t,k;varying vec2 u;void main(){float y=u.y,x=(u.x-.5)*2.+sin(t*23.+y*5.)*.10*y+sin(t*41.)*.05*y;float w=.62*sqrt(max(0.,y*3.2))*pow(max(0.,1.-y),.72);float d=1.-smoothstep(w*.45,w+.02,abs(x));vec3 c=mix(vec3(5.2,2.6,.55),vec3(6.,1.5,.12),smoothstep(.35,1.,y));c=mix(vec3(.12,.35,1.6),c,smoothstep(.04,.24,y));gl_FragColor=vec4(c*d*k*smoothstep(0.,.05,y),1.);}'});
  const F=new T.Mesh(fg,mF);F.frustumCulled=false;F.visible=false;F.renderOrder=7;sk.add(F);
  const L=[];let nx=0;const r=V(),u=V(),a=V();
  const o={flaka:F,k:0,kT:0,
    fryj(P,D,n=1,sz=.03,op=.34,sp=.03,jt=1.9){for(let i=0;i<n;i++){const q=L[nx]||(L[nx]={p:V(),v:V()});nx=(nx+1)%N;q.p.copy(P);q.v.copy(D).add(V((Math.random()-.5)*sp,(Math.random()-.5)*sp,(Math.random()-.5)*sp));q.t=-i*.045;q.L=jt*(.8+Math.random()*.5);q.s=sz*(.8+Math.random()*.4);q.o=op}},
    frame(dt,cam,t){o.k+=(o.kT-o.k)*(1-Math.exp(-dt*22));F.visible=o.k>.02;if(F.visible){mF.uniforms.t.value=t;mF.uniforms.k.value=o.k*(.86+.14*Math.sin(t*37));F.scale.set(.013*(.6+.4*o.k),.036*o.k*(1+.10*Math.sin(t*29)),1);F.rotation.set(0,Math.atan2(cam.position.x-F.position.x,cam.position.z-F.position.z),0)}
      r.setFromMatrixColumn(cam.matrixWorld,0);u.setFromMatrixColumn(cam.matrixWorld,1);let any=0;for(let i=0;i<N;i++){const q=L[i];if(!q||q.t>q.L){al.fill(0,i*4,i*4+4);if(q)for(let j=0;j<12;j++)pos[i*12+j]=0;continue}any=1;q.t+=dt;const k=cl(q.t/q.L,0,1);if(q.t>0){q.v.multiplyScalar(Math.exp(-dt*2.1));q.v.y+=dt*.10;q.p.addScaledVector(q.v,dt);q.p.x+=Math.sin(q.t*3.1+i)*dt*.02}const s=q.s*(1+k*4.2);
        for(const[j,X,Y]of[[0,-1,-1],[1,1,-1],[2,1,1],[3,-1,1]]){a.copy(q.p).addScaledVector(r,X*s).addScaledVector(u,Y*s);pos[i*12+j*3]=a.x;pos[i*12+j*3+1]=a.y;pos[i*12+j*3+2]=a.z}al.fill(q.t>0?q.o*ss(0,.10,k)*(1-k)**1.4:0,i*4,i*4+4)}
      S.visible=!!any;if(any){g.attributes.position.needsUpdate=true;g.attributes.al.needsUpdate=true}},
    liro(){S.removeFromParent();F.removeFromParent();g.dispose();mS.dispose();fg.dispose();mF.dispose()}};return o}

// ---- pozat e duarve (s: ana), në hapësirën e trupit
const n1=(x,y,z)=>V(x,y,z).normalize();
export function cifti(a,b,sk,W){
  const A=duart(a),B=duart(b),ft=flakaTymi(sk),pak=kutia(a),shk=shkrepsa(a),cig=cigarja(b),L=A[0],R=A[1],D=B[1],pel=p=>V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b.Pelvis)].clone().invert());
  // sendet në dorë: kutia lart kah gishti i madh, shkrepsa në grusht, cigarja mes dy gishtave
  const vë=(h,o,c,x,y)=>{h.grup.add(o);o.position.copy(c);o.quaternion.copy(basis(x,y))},tm=h=>h.n.clone().cross(h.f).multiplyScalar(h.i?-1:1);
  vë(L,pak,L.kut,L.n,tm(L).addScaledVector(L.f,.55));vë(R,shk,R.shk,R.n,tm(R));R.maja=R.shk.clone().add(shk.maja.clone().applyQuaternion(shk.quaternion));pak.visible=shk.visible=cig.visible=false;
  const gj=goja(b,-1),gG=onBone(b,'Head'),gd=n1(-.10,-.10,1),X1=V(1,0,0),nëGojë=()=>{gG.add(cig);cig.position.copy(gj).addScaledVector(gd,-.010);cig.quaternion.setFromUnitVectors(X1,gd)},nëDorë=()=>{D.grup.add(cig);cig.position.copy(D.gC).addScaledVector(D.gA,.027);cig.quaternion.setFromUnitVectors(X1,D.gA.clone().negate())},
    nëMaja=x=>{D.grup.add(cig);cig.position.copy(D.pinch).addScaledVector(D.t,x);cig.quaternion.setFromUnitVectors(X1,D.t.clone().negate())};nëDorë(); // filtri del kah gishti i madh
  // N nga ana e gishtit të madh (T) për dorën e djathtë
  const nT=(T_,F)=>V().crossVectors(T_,F).normalize();
  const xh=(p,h,fg='xhep')=>{const s=h.s,q=pel(p);return{b:'Pelvis',c:V(s*.145,q.y-.115,q.z+.055),F:n1(-s*.05,-1,.05),N:n1(-s*.93,0,-.36),pole:V(s*.55,.05,-.85),g:'gC',fg}};
  const maja=V(),mk=V(),Fm=n1(.62,.22,.76),Fg=n1(.80,.58,.02),P={
    xhL:xh(a,L),xhR:xh(a,R),xhLk:xh(a,L,'kuti'),xhRs:xh(a,R,'shkr'),mban:{c:V(.15,1.10,.29),F:n1(-.30,.25,.9),N:n1(-.85,.30,-.25),pole:V(.6,-.8,-.2),g:'kut',fg:'kuti'},
    ofron:{c:V(.06,1.16,.27),F:n1(.42,.16,.88),N:n1(-.80,.50,.35),pole:V(.4,-.9,-.2),g:'kut',fg:'kuti'},
    marr:{c:V(),wp:()=>L.grup.localToWorld(L.kut.clone().add(V(0,.043,0).applyQuaternion(pak.quaternion))),F:Fm,N:nT(n1(-.05,.83,-.56),Fm),pole:V(-.5,-.85,-.1),g:'pinch',fg:'marr'},
    vë:{b:'Head',c:gj.clone().addScaledVector(gd,.022),F:Fg,N:nT(gd.clone().negate(),Fg),pole:V(-.62,-.78,.05),g:'pinch',fg:'marr'},
    goja:{b:'Head',c:gj.clone().addScaledVector(gd,.017),F:n1(.66,.74,-.02),N:gd.clone().negate(),pole:V(-.62,-.78,.05),g:'gC',fg:'cig'},
    ndez:{c:V(),wp:()=>mk.copy(maja).add(V(0,-.028,0)),F:n1(.50,.20,.84),N:n1(.86,-.05,-.50),pole:V(-.25,-1,-.12),g:'maja',fg:'shkr'},
    mbroj:{b:'Head',c:gj.clone().addScaledVector(gd,LEN-.004).add(V(-.080,-.014,.010)),F:n1(.22,.66,.70),N:n1(1,-.05,-.25),pole:V(-.6,-.8,0),g:'pal',fg:'kup'},
    ul:{c:V(-.15,1.17,.25),F:n1(.42,.70,.56),N:n1(.35,.25,-.90),pole:V(-.55,-.85,-.1),g:'gC',fg:'cig'},lir:{vetGishtat:1,fg:'cig'},qete:{vetGishtat:1,fg:'qete'}};
  for(const h of[...A,...B])h.shko(P.qete,.01);
  // trupi: kush e ndez dhe kush e merr zjarrin përkulen pak njëri kah tjetri
  const kr=[0,0],krT=[0,0],qa=Q(),qb=Q(),ax=V();[[A,a],[B,b]].forEach(([d,p],i)=>d.mes.push(dt=>{kr[i]+=(krT[i]-kr[i])*(1-Math.exp(-dt*4.5));const k=kr[i];if(k<.002)return;p.root.getWorldQuaternion(qa);ax.set(1,0,0).applyQuaternion(qa);const rr=(n,x)=>{const o=p.b[n];if(!o)return;o.getWorldQuaternion(qb).premultiply(qa.setFromAxisAngle(ax,x));o.parent.getWorldQuaternion(qa).invert().multiply(qb);o.quaternion.copy(qa);o.updateMatrixWorld(true)};rr('Spine1',k*.5);rr('Spine2',k*.5);rr('Head',-k*(i?.35:.8))}));
  const Q_=[],o={A,B,P,cig,pak,shk,ft,maja,ndezur:0,thith:0,e:0,fryn:0,rr:null,
    pas:(t,f)=>Q_.push({t,f}),nëGojë,nëDorë,
    // nxjerr kutinë ndërsa ecën
    nxjerr(){L.shko(P.xhL,.42);o.pas(.5,()=>{pak.visible=true;L.shko(P.mban,.55,.10)})},
    // ia jep, ai e merr, ia ndez; zeri() lëshohet kur prek gurin
    jep(zeri){L.shko(P.ofron,.5);D.shko(P.marr,.62,.04);krT[0]=.06;krT[1]=.03;R.shko(P.xhR,.45);
      o.pas(.68,()=>{cig.visible=true;nëMaja(.012);o.rr=0;D.shko(P.vë,.72,.05)});o.pas(.74,()=>L.shko(P.xhLk,.62,0));o.pas(.62,()=>shk.visible=true);o.pas(.92,()=>{R.shko(P.ndez,.82,.10);krT[0]=.19;krT[1]=.06});o.pas(1.34,()=>{pak.visible=false;L.shko(P.xhL,.2)});
      o.pas(1.44,()=>{o.rr=null;nëGojë();D.shko(P.mbroj,.45,.03)});o.pas(1.75,()=>{zeri();o.pas(.07,()=>ft.k=.5);o.pas(.64,()=>ft.k=.6);o.pas(.70,()=>ft.kT=1);o.pas(1.15,()=>{o.ndezur=1;o.thith=1});o.pas(2.18,()=>{ft.kT=0;o.thith=0;R.shko(P.xhRs,.70,.08);krT[0]=krT[1]=0});o.pas(2.12,()=>D.shko(P.goja,.42));o.pas(2.58,()=>{nëDorë();D.shko(P.ul,.65,.05)});o.pas(2.92,()=>{shk.visible=false;R.shko(P.xhR,.15)});o.pas(3.08,()=>{R.shko(P.qete,.6);L.shko(P.qete,.6)});o.pas(2.95,()=>o.fryn=.8)})},
    // një thithje kur nuk flet
    pi(){if(o.puna)return;o.puna=1;D.shko(P.goja,.7,.05);o.pas(.72,()=>o.thith=1);o.pas(1.45,()=>o.thith=0);o.pas(1.55,()=>D.shko(P.ul,.7,.04));o.pas(1.95,()=>o.fryn=.9);o.pas(3.2,()=>o.puna=0)},
    pusho(){krT[0]=krT[1]=0;for(const h of[...A,...B])if(h.k!=P.qete&&h.k!=P.lir)h.shko(h==D&&cig.visible?P.lir:P.qete,.5)}};
  let wt=0,ft_=0;const g0=V(),g1=V();
  const hap=dt=>{const go=[];for(let i=0;i<Q_.length;i++){Q_[i].t-=dt;if(Q_[i].t<=0)go.push(Q_[i])}go.sort((x,y)=>x.t-y.t);for(const q of go){Q_.splice(Q_.indexOf(q),1);q.f()}};
  // maja e cigares llogaritet nga koka e tij, para se dora e tjetrit ta kërkojë
  A.para.push(dt=>{hap(dt);if(o.rr!=null){o.rr+=dt;nëMaja(.012+.020*ss(.15,.6,o.rr))}maja.copy(gj).addScaledVector(gd,LEN-.012);gG.updateWorldMatrix(true,false);gG.localToWorld(maja)});
  B.pas.push(dt=>{cig.updateWorldMatrix(true,true);o.e+=((o.ndezur?o.thith?9:1.6+.5*Math.sin(b.t*2.3):0)-o.e)*(1-Math.exp(-dt*5));cig.th.emissiveIntensity=o.e;cig.hiri.visible=!!o.ndezur;
    if(o.ndezur&&cig.visible){wt+=dt;if(wt>.16){wt=0;ft.fryj(cig.localToWorld(g0.set(LEN+.004,0,0)),g1.set(0,.13,0),1,.0065,.20,.012,1.7)}}
    if(o.fryn>0){o.fryn-=dt;ft_+=dt;if(ft_>.075){ft_=0;gG.updateWorldMatrix(true,false);const m=gG.localToWorld(g0.copy(gj).setX(0));const d=gG.localToWorld(g1.copy(gj).setX(0).add(V(0,-.05,.62))).sub(m);ft.fryj(m,d,1,.020,.30,.10,1.6)}}
    ft.frame(dt,W.c,b.t);if(ft.k>.02){ft.flaka.position.copy(R.grip('maja'));W.zj={p:ft.flaka.position,k:ft.k}}else W.zj=null});
  pas(b,()=>{W.zj=null;cig.liro();ft.liro()});return o}
