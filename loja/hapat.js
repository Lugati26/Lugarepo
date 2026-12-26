// Hapat e vegjël brenda liftit: këmbët rrinë të ngulura në dysheme, trupi kthehet dhe peshon mbi to.
// Kështu njerëzit afrohen te dera, e mbajnë me trup kur godet zombi dhe pastaj kthehen qetë në vendin e vet.
import * as T from 'three';
import {sample} from './human.js';
import {basis} from './cifti.js';
const V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),Q=()=>new T.Quaternion(),cl=(x,a,b)=>x<a?a:x>b?b:x,ss=(a,b,x)=>{x=cl((x-a)/(b-a),0,1);return x*x*(3-2*x)},s5=x=>{x=cl(x,0,1);return x*x*x*(x*(6*x-15)+10)};
const kend=a=>Math.atan2(Math.sin(a),Math.cos(a)),rnd=(a,b)=>a+Math.random()*(b-a),X=V(1,0,0),Y=V(0,1,0),gunga=(a,c,b,x)=>ss(a,c,x)*(1-ss(c,b,x));
export function hapat(p,zh){ // zh: thirret kur këmba bie në dysheme (zhurma e hapit)
  const B=p.b,R=p.root,lind=n=>p.sk.boneInverses[p.bones.indexOf(B[n])].clone().invert(),at=n=>V().setFromMatrixPosition(lind(n)),rot=n=>Q().setFromRotationMatrix(lind(n));
  // këmbët: kockat, gjatësitë dhe qëndrimi i lirë (o vendi, q kthimi) siç është te klipi 'idle', në hapësirën e personit
  const K=[0,1].map(i=>{const e=i?'R_':'L_',a=at(e+'Thigh'),b=at(e+'Calf'),c=at(e+'Foot');return{i,s:i?-1:1,T:B[e+'Thigh'],C:B[e+'Calf'],F:B[e+'Foot'],G:B[e+'Toe0'],l1:a.distanceTo(b),l2:b.distanceTo(c),iT:rot(e+'Thigh').invert(),iC:rot(e+'Calf').invert(),iF:rot(e+'Foot').invert(),mj:at(e+'Toe0').sub(c),o:V(),q:Q(),qg:Q(),P:V(),f:0,y:0,g:0,m:1,A:V(),H:[]}});
  {const n=p.nb,O=new Float32Array(p.A.length),old=n.map(b=>b.quaternion.clone()),r=B.Bip01,op=r.position.clone(),c=p.clip('idle'),j=n.length*4,k=p.leg*100/(c.leg||82);sample(c,0,O);n.forEach((b,i)=>b.quaternion.fromArray(O,i*4));r.position.set(O[j]*k,O[j+1]*k,O[j+2]*k);R.updateMatrixWorld(true);
    const I=R.matrixWorld.clone().invert(),qr=R.getWorldQuaternion(Q()).invert();for(const k of K){k.o.setFromMatrixPosition(k.F.matrixWorld).applyMatrix4(I);k.F.getWorldQuaternion(k.q).premultiply(qr);k.G.getWorldQuaternion(k.qg).premultiply(qr);k.mj.applyQuaternion(k.q.clone().multiply(k.iF))}
    n.forEach((b,i)=>b.quaternion.copy(old[i]));r.position.copy(op);R.updateMatrixWorld(true)}
  let on=0,id=-1,t=0,pl=null,w=0,br=0,brT=0,br0=0,ul=0,sx=0,sz=0,kr=0,krv=0,fp=null,kx=0,kv=0,sh=0,shv=0,imp=0,fr=0,pn=0,ed=0,e=0,fr0=1,lk=null,sG=0,sN=0,shok=null;const L=V(),D=V(),A=V(),C0=V(),B0=V(),TT=V(),PO=V(),HX=V(),d1=V(),d2=V(),m=V(),q1=Q(),q2=Q(),qT=Q(),qC=Q(),qF=Q();
  // vendi i trupit në çastin u të rrugës (0–1)
  const rr=t=>{const s=cl((t-pl.ta)/(pl.tb-pl.ta),0,1),u=s5(s),h=s*(1-s)**3*(1+3*s);return[pl.x0+(pl.x1-pl.x0)*u+pl.vx*h,pl.z0+(pl.z1-pl.z0)*u+pl.vz*h,pl.f0+pl.df*u]},vend=(g,ox,oz)=>{const c=Math.cos(g[2]),s=Math.sin(g[2]);return V(g[0]+ox*c+oz*s,0,g[1]-ox*s+oz*c)};
  // plani: hapat me radhë, secila këmbë bie aty ku trupi do të jetë kur të peshojë mbi të
  function shko(x,z,f,o={}){const a=o.von||0,T_=o.T||1.3,n=o.n||4,ov=.18,d=T_/(n-(n-1)*ov),P=R.position,A0=[P.x,P.z,R.rotation.y];
    if(!on){R.updateMatrixWorld(true);w=0;fp=null;sx=sz=kr=krv=kx=kv=sh=shv=imp=0;for(const k of K){k.P.setFromMatrixPosition(k.F.matrixWorld);k.y0=Math.max(0,k.P.y-k.o.y*R.scale.x);k.P.setY(0);k.f=A0[2];k.y=k.g=0;k.m=1}}else for(const k of K)k.y0=k.y;
    const ia=o.para??(Math.abs(K[0].y0-K[1].y0)>.015?K[0].y0>K[1].y0?0:1:kend(f-A0[2])>0?0:1); // e para niset këmba që është në ajër, ose ajo e anës nga kthehet
    on=1;id=p.mv=(p.mv||0)+1;t=0;pl={x0:A0[0],z0:A0[1],f0:A0[2],x1:x,z1:z,df:kend(f-A0[2]),ta:o.vz?a:a+.02*T_,tb:a+.98*T_,T:a+T_,fn:o.fn,tf:a+(o.tf??.5)*T_,vx:(o.vx||0)*.98*T_,vz:(o.vz||0)*.98*T_}; // vx, vz: shpejtësia që kishte duke ecur
    const G=K.map(k=>({P:k.P.clone(),f:k.f}));for(const k of K)k.H=[];
    for(let j=0;j<n;j++){const i=j%2?1-ia:ia,k=K[i],t0=a+j*d*(1-ov),t1=t0+d,fund=j>=n-2,c=o.qendr?.[i],g=fund?[x,z,A0[2]+pl.df]:rr((t1+a+(j+2)*d*(1-ov))/2),P1=fund&&c?vend(g,c[0],c[1]):vend(g,k.o.x*(fund?1:1.2),k.o.z),f1=g[2]+(fund&&c?c[2]:0),q=vend(rr((t0+t1)/2),k.o.x*1.4,k.o.z);
      k.H.push({a:t0,b:t1,P0:G[i].P,f0:G[i].f,P1,df:kend(f1-G[i].f),M:q.multiplyScalar(2).addScaledVector(G[i].P,-.5).addScaledVector(P1,-.5),h:.03+.035*Math.min(1,G[i].P.distanceTo(P1)/.4)});G[i]={P:P1,f:f1}}}
  const E={
    // te dera: tre hapa të shpejtë, këmba e jashtme përpara e tjetra prapa, duart kapin derën (fn) sa të afrohet trupi
    mbaj(s,fn,von=0,tj=null){const j=s>0?1:0,q=[];q[j]=[(j?-1:1)*.115,.13,(j?-1:1)*.12];q[1-j]=[(j?1:-1)*.12,-.26,(j?1:-1)*.40];shok=tj;brT=1;br0=br;if(p.look!==L){lk=p.look;p.look=L}sG=1;sN=rnd(1.2,2);pn=rnd(0,9);shko(s*.40,.44,Math.PI,{T:rnd(.80,.90),n:3,von,para:j,qendr:q,fn,tf:.46})},
    // mbrapsht në vend: shtyhet nga dera, kthehet nga mesi i liftit me katër hapa; frika: vetëm zmbrapset
    kthehu(s,frika,von=0){const j=s>0?1:0;brT=0;br0=br;shok=null;if(frika)shko(s*.66,.80,Math.PI+s*.35,{T:.62,n:2,para:j,von});else{sG=2;shko(s*.60,.62,-s*.75,{T:rnd(1.25,1.45),n:4,para:j,von})}},
    shko(...a){brT=sG=0;shok=null;if(p.look===L)p.look=lk;shko(...a)},liro(){if(!on)return;id=-1;brT=0;if(p.look===L)p.look=lk},
    get on(){return on},get mbaroi(){return!pl},
    para(dt){if(!on)return;ed+=dt;
      if(p.mv!==id){pl=null;brT=0;if(p.look===L)p.look=lk;w-=dt/.16;if(w<=0){on=0;w=0;br=0;p.breath=fr0}return}
      if(pl||brT)w=Math.min(1,w+dt/.10);
      if(pl){t+=dt;const g=rr(t);R.position.x=g[0];R.position.z=g[1];R.rotation.y=g[2];if(pl.fn&&t>=pl.tf){pl.fn();pl.fn=null}
        for(const k of K){k.m=1;k.y=k.g=0;for(const h of k.H){if(t<h.a)break;const s=(t-h.a)/(h.b-h.a);if(s>=1){k.P.copy(h.P1);k.f=h.f0+h.df;if(!h.z){h.z=1;zh?.(p)}continue}const u=ss(.14,.93,s),v=1-u;k.P.copy(h.P0).multiplyScalar(v*v).addScaledVector(h.M,2*u*v).addScaledVector(h.P1,u*u);k.f=h.f0+h.df*ss(.08,.94,s);k.y=h.h*Math.sin(Math.PI*ss(.10,.97,s));k.g=.50*gunga(0,.28,.66,s)-.10*gunga(.55,.80,1,s);k.m=1-gunga(0,.35,1,s)*.96}if(k.y0&&t<.16)k.y+=k.y0*(1-ss(0,.16,t))}
        if(t>=pl.T){pl=null;if(!brT&&sG==2)sG=0}}
      else if(!brT){w-=dt/.28;if(w<=0&&Math.abs(kr)<.004&&br<.004){on=0;w=br=0;p.breath=fr0;if(p.look===L)p.look=lk}else w=Math.max(0,w)}
      // sytë: te dera sa e mban, me ndonjë shikim te shoku; kur kthehet, koka shkon para trupit
      if(p.look===L){const f=R.rotation.y;if(sG==2&&pl){const u=s5((t+.34-pl.ta)/(pl.tb-pl.ta)),a=pl.f0+pl.df*u;L.set(R.position.x+Math.sin(a)*1.3,1.36+.2*u,R.position.z+Math.cos(a)*1.3);if(t>pl.T*.72)p.look=lk}
        else if(sG==1){const s=R.position.x>0?1:-1;if((sN-=dt)<0){e=e?0:Math.random()<.55&&shok&&!shok.gone?1:2;sN=e?rnd(.5,.9):rnd(1.4,2.8)}if(e==1&&shok&&!shok.gone&&!pl)shok.b.Head.getWorldPosition(L);else L.set(s*(e==2?.30:.13),e==2?1.62:1.40,-.07)}}},
    trup(dt){if(!on)return;const P=R.position,f=R.rotation.y,cs=Math.cos(f),sn=Math.sin(f),sc=R.scale.x,N=Math.max(1,Math.ceil(dt/.009)),h=dt/N;
      br+=(brT-br)*(1-Math.exp(-dt*(brT?6.5:5)));fr+=((brT?1:0)-fr)*(1-Math.exp(-dt*(brT?1.6:.35)));p.breath=fr0*(1+.8*fr);p.br+=dt*2.1*fr;
      // goditja: një shtytje e shkurtër prapa, pastaj trupi e kthen; pa dridhje
      if(p.godit){p.godit=0;if(brT){imp=.72*rnd(.85,1.2);if(p.bl<=0)p.bl=.0001}}
      const v=fp==null||dt<=0?0:cl(kend(f-fp)/dt,-7,7);fp=f;let fl=f;if(pl){const u=rr(t+.17);fl=u[2]}
      for(let i=0;i<N;i++){const a=Math.min(imp,h*14);imp-=a;kv+=a-h*(110*kx+15*kv);kx+=kv*h;krv+=h*(170*(fl-f-kr)-18*krv);kr+=krv*h;shv+=h*(60*(-.055*v-sh)-8*shv);sh+=shv*h}
      const ef=br*(.5*Math.sin(ed*2.0+pn)+.5*Math.sin(ed*3.1+pn*2)),ej=br*Math.sin(ed*1.3+pn*3),akt=Math.max(br,pl?1:w);
      // pesha: legeni shkon mbi këmbën që mban
      let a=0,b=0,c=0;for(const k of K){a+=k.P.x*k.m;b+=k.P.z*k.m;c+=k.m}a=a/c-P.x;b=b/c-P.z;const q=1-Math.exp(-dt*11);sx+=((a*cs-b*sn)*.34*akt-sx)*q;sz+=((a*sn+b*cs)*.30*akt-sz)*q;
      const r=B.Bip01;r.position.x+=(sx+.004*ej)/sc;r.position.z+=(sz+br*.075+.003*ef-.55*kx)/sc;
      let fk=0;c=0;for(const k of K){const z=k.m*k.m+.05;fk+=kend(k.f-f)*z;c+=z}fk=cl(fk/c,-.7,.7)*.62*akt;r.updateMatrixWorld(true);p.rotW(B.Pelvis,Y,fk);if(br>.01)p.rotW(B.Pelvis,X,.06*br);
      // sa duhet ulur legeni që këmbët ta arrijnë dyshemenë; për këmbën e mbetur prapa ngrihet thembra (kembe), jo gjunjët
      const mi=.006*(pl?1:0)+.022*br+.25*Math.max(0,kx);let nev=mi*w;for(const k of K){A.setFromMatrixPosition(k.T.matrixWorld);const x=k.P.x-A.x,z=k.P.z-A.z,l=(k.l1+k.l2)*sc*.994,mx=k.o.y*sc+k.y+Math.sqrt(Math.max(.05,l*l-x*x-z*z)),para=ss(-.02,.10,x*Math.sin(k.f)+z*Math.cos(k.f));nev=Math.max(nev,Math.min(A.y-mx+.002,mi+.008+.04*para)*w*ss(0,.5,k.m))}
      ul+=(nev-ul)*(1-Math.exp(-dt*(nev>ul?26:9)));r.position.y-=ul/sc;r.updateMatrixWorld(true);
      p.rotW(B.Spine1,X,.155*br+.035*(pl&&brT?1-br:0)+.008*ef-1.6*kx);p.rotW(B.Spine1,Y,-fk+kr*.5);p.rotW(B.Spine2,Y,kr*.5);if(Math.abs(kx)>.0005)p.rotW(B.Neck,X,1.25*kx);
      if(Math.abs(sh)>.002){p.rotW(B.L_UpperArm,X,sh);p.rotW(B.R_UpperArm,X,-sh)}
      if(w>0)for(const k of K)kembe(k,fk+f)}};
  // këmba me dy kocka: nga klipi (w=0) te gjurma (w=1), gjuri shikon mes legenit dhe shputës
  const vendos=(b,q)=>{b.parent.getWorldQuaternion(q2).invert();b.quaternion.copy(q2.multiply(q));b.updateMatrixWorld(true)};
  function kembe(k,fl){const sc=R.scale.x;A.setFromMatrixPosition(k.T.matrixWorld);B0.setFromMatrixPosition(k.C.matrixWorld);C0.setFromMatrixPosition(k.F.matrixWorld);k.T.getWorldQuaternion(qT);k.C.getWorldQuaternion(qC);k.F.getWorldQuaternion(qF);
    const ry=q1.setFromAxisAngle(Y,k.f);m.copy(k.mj).multiplyScalar(sc).applyQuaternion(ry);const qk=ry.clone().multiply(k.q),qg=ry.clone().multiply(k.qg);TT.set(k.P.x,k.o.y*sc+k.y,k.P.z);
    HX.set(m.z,0,-m.x).normalize();const mx=(k.l1+k.l2)*sc*.994,them=g=>D.copy(m).negate().applyQuaternion(q2.setFromAxisAngle(HX,g)).add(m).add(TT);let G=k.g;if(k.m>.3&&A.distanceTo(TT)>mx){let a=0,b=.85;for(let i=0;i<7;i++){const c=(a+b)/2;them(c).distanceTo(A)>mx?a=c:b=c}G=Math.max(G,b)}
    if(Math.abs(G)>.001){if(G>0)TT.copy(them(G));qk.premultiply(q2.setFromAxisAngle(HX,G));qg.premultiply(q2.setFromAxisAngle(HX,G*(G>0?.12:1)))}
    TT.lerpVectors(C0,TT,w);D.copy(TT).sub(A);const l1=k.l1*sc,l2=k.l2*sc,d=cl(D.length(),.2,(l1+l2)*.9985);D.normalize();
    HX.copy(X).applyQuaternion(q2.copy(qT).multiply(k.iT));const a=fl+kend(k.f-fl)*.55;PO.crossVectors(D,HX).normalize().multiplyScalar(1-w);PO.x+=Math.sin(a)*w;PO.z+=Math.cos(a)*w;PO.addScaledVector(D,-PO.dot(D)).normalize();
    const ca=cl((l1*l1+d*d-l2*l2)/(2*l1*d),-1,1);d1.copy(D).multiplyScalar(ca).addScaledVector(PO,Math.sqrt(1-ca*ca));d2.copy(D).multiplyScalar(d).addScaledVector(d1,-l1).normalize();const bo=V().crossVectors(PO,D);
    vendos(k.T,basis(bo,d1).multiply(basis(HX,B0.clone().sub(A)).invert()).multiply(qT));HX.copy(X).applyQuaternion(q2.copy(qC).multiply(k.iC));vendos(k.C,basis(bo,d2).multiply(basis(HX,C0.clone().sub(B0)).invert()).multiply(qC));
    vendos(k.F,qF.slerp(qk,w));k.G.getWorldQuaternion(qF);vendos(k.G,qF.slerp(qg,w))}
  fr0=p.breath;return E}
