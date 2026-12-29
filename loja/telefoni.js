// Telefoni në dorë: gishtat mbyllen rreth tij derisa ta prekin (pa hyrë brenda), rri te veshi,
// dhe në fund të bisedës shikohet ekrani, zbret dhe futet në xhep.
import * as T from 'three';
import {onBone} from './lugati.js';
const V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),Q=()=>new T.Quaternion(),cl=(x,a,b)=>x<a?a:x>b?b:x,ss=(a,b,x)=>{x=cl((x-a)/(b-a),0,1);return x*x*(3-2*x)};
export const TW=.0715,TH=.149,TD=.0084; // gjerësia, gjatësia, trashësia
const basis=(x,y)=>{y=y.clone().normalize();x=x.clone().addScaledVector(y,-x.dot(y)).normalize();return Q().setFromRotationMatrix(new T.Matrix4().makeBasis(x,y,V().crossVectors(x,y)))};
// largësia nga telefoni (kuti me cepa të rrumbullakosura); x trashësia, y gjatësia, z gjerësia
const sdf=q=>{const r=.0035,a=Math.abs(q.x)-TD/2+r,b=Math.abs(q.y)-TH/2+r,c=Math.abs(q.z)-TW/2+r;return Math.hypot(Math.max(a,0),Math.max(b,0),Math.max(c,0))+Math.min(0,Math.max(a,b,c))-r};

const RUAJ=[]; // kapja llogaritet vetëm një herë për secilën dorë
function pajisja(p){
  const g=new T.Group(),mk=(w,h,d,r,m)=>{const q=new T.Shape(),a=w/2,b=h/2;q.moveTo(-a+r,-b);q.lineTo(a-r,-b);q.quadraticCurveTo(a,-b,a,-b+r);q.lineTo(a,b-r);q.quadraticCurveTo(a,b,a-r,b);q.lineTo(-a+r,b);q.quadraticCurveTo(-a,b,-a,b-r);q.lineTo(-a,-b+r);q.quadraticCurveTo(-a,-b,-a+r,-b);const v=Math.min(.0014,d*.3),e=new T.ExtrudeGeometry(q,{depth:d-2*v,bevelEnabled:true,bevelSize:v,bevelOffset:-v,bevelThickness:v,bevelSegments:3,curveSegments:8});e.translate(0,0,-d/2+v);e.rotateY(Math.PI/2);const x=new T.Mesh(e,m);x.castShadow=true;x.frustumCulled=false;return x};
  const body=new T.MeshStandardMaterial({color:'#1b1e24',roughness:.34,metalness:.55}),scr=new T.MeshStandardMaterial({color:'#030405',roughness:.12,emissive:'#7fa6d8',emissiveIntensity:.9}),gl=new T.MeshStandardMaterial({color:'#05060a',roughness:.08,metalness:.3});p.mats.push(body,scr,gl);
  g.add(mk(TW,TH,TD,.010,body));const sc=mk(TW-.005,TH-.005,.0006,.008,scr);sc.position.x=-TD/2;g.add(sc);const c=mk(.027,.031,.0018,.007,body);c.position.set(TD/2+.0006,.053,.017);g.add(c);
  for(const y of[-.0065,.0065]){const l=new T.Mesh(new T.CylinderGeometry(.0052,.0052,.0014,18),gl);l.rotation.z=Math.PI/2;l.position.set(TD/2+.0018,.053+y,.017);g.add(l)}
  g.scr=scr;return g}

export function telefoni(p,i){
  const s=i?-1:1,pre=i?'R_':'L_',hN=pre+'Hand',B=p.b,idx=n=>p.bones.indexOf(B[n]),bw=n=>p.sk.boneInverses[idx(n)].clone().invert(),at=n=>V().setFromMatrixPosition(bw(n)),rot=n=>Q().setFromRotationMatrix(bw(n));
  // ---- dora në pozën bazë: f gishtat, t ana e gishtit të madh, n pëllëmba
  const h0=at(hN),kn=at(pre+'Finger2'),f=kn.clone().sub(h0).normalize(),L=kn.distanceTo(h0),t=at(pre+'Finger1').sub(at(pre+'Finger4'));t.addScaledVector(f,-t.dot(f)).normalize();const n=i?V().crossVectors(t,f):V().crossVectors(f,t);
  const body=p.h.parts.find(q=>q.k=='body').g.attributes,own={};{const P=body.position,I=body.skinIndex,W=body.skinWeight;for(let j=0;j<P.count;j++){let b=0,w=0;for(let k=0;k<4;k++){const x=W.getComponent(j,k);if(x>w){w=x;b=I.getComponent(j,k)}}(own[b]??=[]).push(V().fromBufferAttribute(P,j))}}
  const vs=m=>own[idx(m)]||[];
  // ---- gishtat: kockat, maja dhe trashësia merren nga vetë rrjeta
  const FG=[];for(let k=0;k<5;k++){const N=[0,1,2].map(j=>pre+'Finger'+k+(j||'')),P=N.map(at),d=P[2].clone().sub(P[1]).normalize();let far=0;for(const v of vs(N[2]))far=Math.max(far,v.clone().sub(P[2]).dot(d));P.push(P[2].clone().addScaledVector(d,far*.9));
    const r=[0,1,2].map(j=>{const a=P[j],e=P[j+1].clone().sub(a),l=e.length();e.normalize();const R=vs(N[j]).map(v=>{const q=v.clone().sub(a),u=q.dot(e);return u>l*.2&&u<l*.85?q.addScaledVector(e,-u).length():0}).filter(x=>x).sort((x,y)=>x-y);return R.length?R[R.length*.7|0]:.008});
    const d0=P[1].clone().sub(P[0]).normalize(),ax=k?V().crossVectors(d,n).normalize():V().crossVectors(d0,at(pre+'Finger1').sub(P[0]).addScaledVector(n,.03)).normalize();FG.push({k,N,P,r,ax,B:N.map(rot)})}
  const HB=rot(hN),HI=HB.clone().invert();
  const qa=Q(),qb=Q(),R=[Q(),Q(),Q()],J=[V(),V(),V(),V()],tmp=V();
  const fk=(F,a)=>{ // a: [përkulja1, përkulja2, përkulja3, hapja, (rrotullimi i gishtit të madh)]
    R[0].setFromAxisAngle(n,a[3]||0);if(F.k==0)R[0].multiply(qa.setFromAxisAngle(f,a[4]));R[0].multiply(qa.setFromAxisAngle(F.ax,a[0]));R[1].copy(R[0]).multiply(qa.setFromAxisAngle(F.ax,a[1]));R[2].copy(R[1]).multiply(qa.setFromAxisAngle(F.ax,a[2]));
    J[0].copy(F.P[0]);for(let j=0;j<3;j++)J[j+1].copy(F.P[j+1]).sub(F.P[j]).applyQuaternion(R[j]).add(J[j])};
  // ---- kapja: vendi i telefonit në dorë + këndet e gishtave që e prekin
  function kap(th,cy,cz,gap,edge,prev){ // th: këndi i gishtave me telefonin; cy,cz: qendra larg nyjës së gishtit të mesit; edge: majat në buzë (1) a shtrirë në shpinë (0)
    const Y=f.clone().multiplyScalar(Math.cos(th)).addScaledVector(t,Math.sin(th)),X=n.clone().negate(),q=basis(X,Y),qi=q.clone().invert(),zf=Math.sign(f.clone().addScaledVector(Y,-f.dot(Y)).applyQuaternion(qi).z)||1,Wz=V(0,0,zf).applyQuaternion(q),c=kn.clone().addScaledVector(Y,cy).addScaledVector(Wz,cz);c.addScaledVector(n,-c.clone().sub(h0).dot(n));
    // shpina e telefonit mbi mishin e pëllëmbës
    const hs=[];for(const v of[...vs(hN),...[1,2,3,4].flatMap(k=>vs(pre+'Finger'+k))]){const l=v.clone().sub(c).applyQuaternion(qi);if(Math.abs(l.y)<TH/2&&Math.abs(l.z)<TW/2)hs.push(v.clone().sub(h0).dot(n))}hs.sort((a,b)=>a-b);const up=hs.length?hs[hs.length-1]-.0008*(1-edge)-.0025*edge:.012;c.addScaledVector(n,up+TD/2+.0004+gap);
    // cila anë e telefonit është kah majat e gishtave
    const ang=FG.map(F=>{const eg=F.k>1?edge:0;
      const th_=F.k==0,cost=a=>{fk(F,a);let C=0;for(let j=0;j<3;j++)for(let u=0;u<5;u++){if(j==0&&u<2)continue;tmp.lerpVectors(J[j],J[j+1],(u+.5)/5).sub(c).applyQuaternion(qi);const r=F.r[j],d=sdf(tmp)-r-.0006;if(d<0)C+=d*d*6e5;else C+=d*d*(th_?j==2?900:60:eg>.5?j==2?500:30:j==2?1500:500);
          // majat s'dalin përtej ekranit, se aty është faqja
          const o=-tmp.x+r-TD/2-(th_?.004:.0065);if(o>0)C+=o*o*4e4}
        tmp.copy(J[3]).sub(c).applyQuaternion(qi);
        if(th_){const dz=tmp.z+zf*(TW/2+F.r[2]),dy=tmp.y-(cy>.03?-.03:.018);C+=dz*dz*2500+dy*dy*200+tmp.x*tmp.x*900}else if(eg){const dz=tmp.z-zf*(TW/2+F.r[2]*.75),dx=tmp.x-.0035;C+=(dz*dz*2600+dx*dx*2600)*eg}
        const lim=th_?[[-.5,.9],[-.15,.9],[-.1,1.1],[-.8,.8],[-.9,.9]]:[[-.18,.5+.85*eg],[0,.35+1.2*eg],[0,.3+.85*eg],[-.16,.16]];for(let j=0;j<a.length;j++){const[l,h]=lim[j];if(a[j]<l)C+=(l-a[j])**2*40;if(a[j]>h)C+=(a[j]-h)**2*40}
        // gisht natyral: nyja e fundit përkulet së bashku me të mesmen
        if(!th_){const e=a[2]-a[1]*.62;C+=(a[1]*a[1]+a[2]*a[2])*.02*(1-eg)+e*e*.09+(a[3]-(2-F.k)*.03)**2*.6}else C+=(a[3]**2+a[4]**2)*.02;return C};
      let best=null,bc=1e9;for(const st of prev?[prev.ang[F.k],...(th_?[]:[[0,.05,.05,0]])]:th_?[[0,.2,.2,0,0],[.4,.2,.3,.3,.3],[.3,.3,.3,-.3,-.4],[0,.1,.4,.4,-.4]]:[[0,.05,.05,0],[.1,.3,.2,0],[.4,.8,.5,0]]){let a=[...st],C=cost(a),h=.25;for(let it=0;it<90&&h>.002;it++){let ok=0;for(let j=0;j<a.length;j++)for(const g of[h,-h]){const b=[...a];b[j]+=g;const D=cost(b);if(D<C){a=b;C=D;ok=1}}if(!ok)h*=.6}if(C<bc){bc=C;best=a}}return best});
    return{q,c,ang}}
  const GM=RUAJ[i]||[];if(!GM.length){for(const u of[0,.25,.5,.75,1])GM.push(kap(.66+(.10-.66)*u,.012+.036*u,.007*(1-u),.011*(1-u),1-u,GM[GM.length-1]));RUAJ[i]=GM}
  const rel=G=>{G.rq=HI.clone().multiply(G.q);G.rp=G.c.clone().sub(h0).applyQuaternion(HI)};GM.forEach(rel);
  // lëvizja e lirë e gishtave pas xhepit vjen nga klipi vetë
  const grup=onBone(p,hN),tel=pajisja(p);grup.add(tel);tel.visible=false;
  // ---- te veshi (hapësira e kokës): këndi zgjidhet që telefoni t'i rrijë afër veshit e faqes
  const hd=p.h.parts.find(q=>q.k=='head').g.attributes.position;let top=-9;for(let j=0;j<hd.count;j++)top=Math.max(top,hd.getY(j));const ear=V(),HV=[];{let mx=0;for(let j=0;j<hd.count;j++){const y=hd.getY(j),x=hd.getX(j)*s;if(x>.02&&y>top-.26)HV.push(V().fromBufferAttribute(hd,j));if(y<top-.10&&y>top-.17&&x>mx){mx=x;ear.fromBufferAttribute(hd,j)}}}
  let E=null;for(let k=0;k<=12;k++){const ti=-.05+k*.03,Y=V(s*ti,.83,-.555).normalize(),X=V(s,0,0),q=basis(X,Y),qi=q.clone().invert(),c=V(0,ear.y,ear.z).addScaledVector(Y,-.052);c.x=0;
    const X_=V(1,0,0).applyQuaternion(q);let m=-9,sum=0,cnt=0;const H=[];for(const v of HV){const l=v.clone().sub(c).applyQuaternion(qi);if(Math.abs(l.y)<TH/2&&Math.abs(l.z)<TW/2){const e=v.distanceTo(ear)<.036?.006:0,cap=v.y>top-.112?.0055:0;H.push(l.x-e+cap)}}for(const x of H)m=Math.max(m,x);for(const x of H){sum+=m-x;cnt++}const sc=sum/cnt;if(!E||sc<E.sc)E={sc,q,c:c.clone().addScaledVector(X_,m+TD/2+.0012)}}
  // ---- pozat e tjera, në hapësirën e trupit: qendra, maja e telefonit, shpina e tij
  const pel=at('Pelvis'),chest=at('Spine2'),top_=(n_,y,x)=>({b:n_,c:y[0],q:basis(y[2],y[1]),pole:x});
  const K1=top_('Spine2',[V(s*.115,chest.y+.015,chest.z+.29),V(s*-.12,.80,.58),V(s*.10,-.60,.80)],V(s*.75,-.65,-.15)),
    K2=top_('Pelvis',[V(s*.205,pel.y-.045,pel.z+.115),V(s*-.10,-.97,-.06),V(s*.90,-.06,.42)],V(s*.55,.05,-.85)),
    K3=top_('Pelvis',[V(s*.130,pel.y-.175,pel.z+.060),V(s*-.02,-1,-.02),V(s*.93,0,.36)],V(s*.55,.05,-.85)),
    // live: larg në dorë para fytyrës, ekrani kah ai
    KL=top_('Spine2',[V(s*.085,chest.y+.135,chest.z+.385),V(s*-.06,.90,.43),V(s*.08,-.43,.90)],V(s*.80,-.60,-.10)),
    pE=V(-s*.18,-.66,.72);
  // ---- krahu: bërryli në rrafshin e vet, rrotullimi i kyçit ndahet me parakrahun
  const U=B[pre+'UpperArm'],F_=B[pre+'Forearm'],Hb=B[hN],u0=at(pre+'UpperArm'),e0=at(pre+'Forearm'),l1=u0.distanceTo(e0),l2=e0.distanceTo(h0),ub=e0.clone().sub(u0).normalize(),fb=h0.clone().sub(e0).normalize(),hb=V().crossVectors(ub,fb);if(hb.length()<.04)hb.crossVectors(ub,V(0,0,1));hb.normalize();
  const bU=basis(hb,ub).invert().multiply(rot(pre+'UpperArm')),bF=basis(hb,fb).invert().multiply(rot(pre+'Forearm')),relH=rot(pre+'Forearm').invert().multiply(HB);
  const A=V(),D=V(),PL=V(),el=V(),hw=V(),ud=V(),fd=V(),q1=Q(),q2=Q(),q3=Q(),setW=(b,q,w)=>{b.parent.getWorldQuaternion(q3).invert().multiply(q);b.quaternion.slerp(q3,w);b.updateMatrixWorld(true)};
  function krahu(W,q,pole,w){U.getWorldPosition(A);D.copy(W).sub(A);const d=cl(D.length(),.10,(l1+l2)*.992);D.normalize();PL.copy(pole).addScaledVector(D,-pole.dot(D)).normalize();const ca=cl((l1*l1+d*d-l2*l2)/(2*l1*d),-1,1);el.copy(D).multiplyScalar(l1*ca).addScaledVector(PL,l1*Math.sqrt(1-ca*ca));ud.copy(el).normalize();fd.copy(D).multiplyScalar(d).sub(el).normalize();hw.crossVectors(ud,fd).normalize();
    const uq=basis(hw,ud).multiply(bU),fq=basis(hw,fd).multiply(bF);q1.copy(fq).multiply(relH).invert().premultiply(q);const k=q1.x*fd.x+q1.y*fd.y+q1.z*fd.z;let an=2*Math.atan2(k,q1.w);if(an>Math.PI)an-=2*Math.PI;if(an<-Math.PI)an+=2*Math.PI;p.tw_=an;p.wb_=Math.acos(cl(V().copy(f).applyQuaternion(HI).applyQuaternion(q).dot(fd),-1,1));
    fq.premultiply(q2.setFromAxisAngle(fd,an*.62));uq.premultiply(q2.setFromAxisAngle(ud,an*.10));setW(U,uq,w);setW(F_,fq,w);setW(Hb,q,w)}
  // ---- koha: 0 te veshi … S dora e lirë; kthimi (nxjerrja nga xhepi) është e njëjta rrugë mbrapsht
  function set(v,snap){on=v;set.zgj=v&&set.bie?1:0;if(snap)k=v?set.live?1.05:0:S} // bie: po bie zilja; zgj: u ngrit për t'u lajmëruar; live: e mban para fytyrës dhe flet; syte 0: shikon diku tjetër
  const S=3.25,up=p.update.bind(p);let k=S,on=0;const pc=V(),pq=Q(),a1=V(),b1=Q(),pole=V(),rq=Q(),m4=new T.Matrix4(),hp=V(),hq=Q(),eye=V(),G={rp:V(),rq:Q(),ang:null};
  const pose=(K,c,q)=>{const b=B[K.b];m4.multiplyMatrices(b.matrixWorld,p.sk.boneInverses[p.bones.indexOf(b)]);c.copy(K.c).applyMatrix4(m4);q.setFromRotationMatrix(m4).multiply(K.q)},KE={b:'Head',c:E.c,q:E.q};
  const mix=(K,u,arc)=>{pose(K,a1,b1);pc.lerp(a1,u);pq.slerp(b1,u);if(arc){const z=Math.sin(Math.PI*u)*arc;pc.addScaledVector(V(s*.6,0,.8).applyQuaternion(rq),z)}};
  p.telW??=[0,0]; // sa i mban telefoni gishtat e secilës dorë: aq hiqen pozat tjera (cifti.js), që gishtat të mos hyjnë në telefon
  p.update=(dt,cam)=>{
    {const k0=k;k=cl(k+(on?-dt*1.15:dt),0,S);if(on&&(set.bie||set.live)&&k0>=1.05)k=Math.max(k,1.05)} // sa bie zilja, e mban para fytyrës dhe e shikon
    if(k>=S){p.eyeOn=null;p.telW[i]=0;if(p.tl_){p.tilt=0;p.tl_=0}tel.visible=false;return up(dt,cam)}
    p.eyeOn=k>.45&&k<(on?2.2:1.35)&&set.syte!==0?tel.getWorldPosition(eye):null;p.tilt=-s*.085*(1-ss(0,.6,k));p.tl_=1;up(dt,cam);{const c=1-ss(.1,.9,k);if(c>0){p.rotW(B[pre+'Clavicle'],V(0,1,0),-s*.16*c);p.rotW(B[pre+'Clavicle'],V(0,0,1),s*.07*c)}}p.root.updateMatrixWorld(true);p.root.getWorldQuaternion(rq);
    // rruga: veshi → para gjoksit → mbi xhep → në xhep → dora del
    pose(KE,pc,pq);pole.copy(pE);const u1=ss(0,.72,k),u2=ss(1.2,1.95,k),u3=ss(1.9,2.3,k)-ss(2.5,2.85,k);
    if(u1>0){mix(set.live?KL:K1,u1,.05);pole.lerp(K1.pole,u1)}if(u2>0){mix(K2,u2,.07);pole.lerp(K2.pole,u2)}if(u3>0)mix(K3,u3);pole.applyQuaternion(rq);
    const w=1-ss(2.75,S,k),fw=w*(1-ss(2.45,2.9,k)*.8),g=ss(.95,1.7,k)*4,gi=Math.min(3,g|0),gu=g-gi,a=GM[gi],b=GM[gi+1];G.rp.lerpVectors(a.rp,b.rp,gu);G.rq.slerpQuaternions(a.rq,b.rq,gu);
    hq.copy(pq).multiply(q1.copy(G.rq).invert());hp.copy(G.rp).negate().applyQuaternion(hq).add(pc);krahu(hp,hq,pole,w);
    p.telW[i]=fw;for(const F of FG){const A_=a.ang[F.k],B_=b.ang[F.k];fk(F,A_.map((x,j)=>x+(B_[j]-x)*gu));for(let j=0;j<3;j++){const bn=B[F.N[j]];if(j)qa.copy(R[j-1]).multiply(F.B[j-1]);else qa.copy(HB);qa.invert().multiply(R[j]).multiply(F.B[j]);bn.quaternion.slerp(qa,fw)}}
    Hb.updateMatrixWorld(true);
    grup.updateMatrixWorld(true);tel.position.copy(G.rp).applyQuaternion(HB).add(h0);tel.quaternion.copy(HB).multiply(G.rq);tel.visible=k<2.42;tel.scr.emissiveIntensity=on&&set.zgj?(set.bie?.75+.35*Math.sin(p.t*9):.9*ss(0,.5,k)+.05):.9*(set.live&&on?1:1-ss(.98,1.04,k));if(set.bie&&k<2.4)tel.position.x+=Math.sin(p.t*190)*.0006;tel.updateMatrixWorld(true)};
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)tel.traverse(x=>x.geometry?.dispose());d0()};
  Object.defineProperty(set,'k',{get:()=>k});return Object.assign(set,{tel,GM,FG,own,idx,E})}
