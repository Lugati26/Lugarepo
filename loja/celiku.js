// Çeliku: sobë e vjetër gize që ecën, me çifte në kutinë e çiftelisë. Kabllori: krijesë prej kabllosh të liftit, me llambë në vend të kokës
import * as T from 'three';
import {onBone} from './lugati.js';
import {duart,basis,flakaTymi} from './cifti.js';
const V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),Q=()=>new T.Quaternion(),cl=(x,a,b)=>x<a?a:x>b?b:x,ss=(a,b,x)=>{x=cl((x-a)/(b-a),0,1);return x*x*(3-2*x)},rnd=(a,b)=>a+Math.random()*(b-a),Y=V(0,1,0);
// ---- ndërtuesi: pjesët mblidhen sipas kockës e materialit, që secila kockë të vizatohet me pak thirrje
function punishte(p){
  const L=new Map(),geos=[],mats={},at=n=>V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b[n])].clone().invert());
  const o={at,mats,mat(k,x){const m=new T.MeshStandardMaterial(x);p.mats.push(m);return mats[k]=m},
    vë(b,m,g){const k=b+'|'+m;(L.get(k)||L.set(k,[]).get(k)).push(g.index?g.toNonIndexed():g);return g},
    seg(b,m,a,c,r0,r1=r0,n=14){const d=c.clone().sub(a),g=new T.CylinderGeometry(r1,r0,d.length(),n);g.applyQuaternion(Q().setFromUnitVectors(Y,d.normalize()));g.translate((a.x+c.x)/2,(a.y+c.y)/2,(a.z+c.z)/2);return o.vë(b,m,g)},
    top(b,m,c,r,sy=1,sz=1){const g=new T.SphereGeometry(r,18,12);g.scale(1,sy,sz);g.translate(c.x,c.y,c.z);return o.vë(b,m,g)},
    unaz(b,m,c,r,t,d=Y,sz=1){const g=new T.TorusGeometry(r,t,8,26);g.applyQuaternion(Q().setFromUnitVectors(V(0,0,1),d.clone().normalize()));if(sz!=1)g.scale(1,1,sz);g.translate(c.x,c.y,c.z);return o.vë(b,m,g)},
    kuti(b,m,c,w,h,d,rx=0,rz=0){const g=new T.BoxGeometry(w,h,d);g.rotateX(rx);g.rotateZ(rz);g.translate(c.x,c.y,c.z);return o.vë(b,m,g)},
    fije(b,m,P,r,n=14){return o.vë(b,m,new T.TubeGeometry(new T.CatmullRomCurve3(P),n,r,6))},
    mbaro(){const out={},G={};for(const[k,A]of L){const[b,m]=k.split('|');let n=0;for(const g of A)n+=g.attributes.position.count;const ps=new Float32Array(n*3),nr=new Float32Array(n*3);let i=0;for(const g of A){ps.set(g.attributes.position.array,i);nr.set(g.attributes.normal.array,i);i+=g.attributes.position.array.length;g.dispose()}
        const g=new T.BufferGeometry();g.setAttribute('position',new T.BufferAttribute(ps,3));g.setAttribute('normal',new T.BufferAttribute(nr,3));geos.push(g);const x=new T.Mesh(g,mats[m]);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;(G[b]??=onBone(p,b)).add(x);out[k]=x}return out}};
  for(const k in p.mesh)p.mesh[k].visible=false;const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)geos.forEach(g=>g.dispose());d0()};return o}
const gishtat=(o,fn)=>{for(const s of['L_','R_'])for(let k=0;k<5;k++){const N=[0,1,2].map(j=>s+'Finger'+k+(j||'')),P=N.map(o.at);P.push(P[2].clone().add(P[2].clone().sub(P[1]).multiplyScalar(k?.95:1)));fn(s,k,N,P)}};

// ================= ÇELIKU
export function celiku(p){
  const o=punishte(p),{at}=o;o.mat('gize',{color:'#23282a',roughness:.62,metalness:.55});o.mat('jesh',{color:'#2f6152',roughness:.38,metalness:.25});o.mat('baker',{color:'#b5683a',roughness:.34,metalness:.85});
  const prush=o.mat('prush',{color:'#2a0a02',emissive:'#ff5a14',emissiveIntensity:1.6,roughness:1}),xham=o.mat('xham',{color:'#3a2a10',emissive:'#ffc060',emissiveIntensity:1.5,roughness:.15});
  const pel=at('Pelvis'),s1=at('Spine1'),s2=at('Spine2'),nk=at('Neck'),hd=at('Head');
  // trungu: sobë e rrumbullakët me derë prushi
  const c=V(0,(s2.y+nk.y)/2-.045,s2.z+.035),yp=pel.y+.06,F=c.z+.150;
  o.top('Spine2','jesh',V(0,c.y,c.z),.195,1.02,.80);o.seg('Spine1','jesh',V(0,yp+.05,c.z-.01),V(0,c.y-.03,c.z),.150,.182,28);for(const[y,r]of[[yp+.07,.158],[c.y-.10,.186]])o.unaz('Spine1','baker',V(0,y,c.z-.005),r,.010,Y);
  o.top('Pelvis','gize',V(0,pel.y+.02,pel.z+.01),.150,.72,.82);o.unaz('Pelvis','baker',V(0,pel.y+.075,pel.z+.01),.142,.011,Y,.85);
  // dera e sobës: prushi, shufrat, menteshat, doreza
  o.kuti('Spine2','prush',V(0,c.y-.02,F-.006),.150,.105,.012);o.kuti('Spine2','gize',V(0,c.y+.043,F+.004),.186,.022,.030);o.kuti('Spine2','gize',V(0,c.y-.083,F+.002),.186,.022,.034);for(const s of[-1,1])o.kuti('Spine2','gize',V(s*.084,c.y-.02,F),.020,.13,.032);
  for(let i=-2;i<=2;i++)o.seg('Spine2','gize',V(i*.027,c.y-.075,F+.006),V(i*.027,c.y+.035,F+.006),.0052,.0052,8);o.seg('Spine2','baker',V(.100,c.y-.05,F-.004),V(.100,c.y+.012,F-.004),.008,.008,10);o.top('Spine2','baker',V(-.100,c.y-.02,F+.016),.012);
  for(let i=0;i<14;i++){const a=i/14*Math.PI*2;o.top('Spine2','baker',V(Math.sin(a)*.182,c.y+.088,c.z+Math.cos(a)*.142),.0065)}
  // oxhaku mbi supin e majtë
  const ox=V(.105,nk.y+.02,c.z-.115);o.seg('Spine2','gize',V(ox.x,c.y,ox.z),V(ox.x,ox.y+.13,ox.z),.026,.026,16);o.unaz('Spine2','baker',V(ox.x,ox.y+.02,ox.z),.028,.005);o.seg('Spine2','gize',V(ox.x,ox.y+.15,ox.z),V(ox.x,ox.y+.18,ox.z),.044,.010,16);for(const s of[-1,1])o.seg('Spine2','gize',V(ox.x+s*.02,ox.y+.12,ox.z),V(ox.x+s*.026,ox.y+.155,ox.z),.003);
  // koka: kazan i vogël me një xham të rrumbullakët dhe kapak si çajnik
  const h=V(0,hd.y+.085,hd.z+.030);o.seg('Neck','gize',V(0,nk.y-.03,nk.z),V(0,h.y-.07,h.z-.01),.050,.044,16);for(let i=0;i<3;i++)o.unaz('Neck','baker',V(0,nk.y+.012+i*.020,nk.z+.006),.050,.005);
  o.seg('Head','jesh',V(0,h.y-.085,h.z),V(0,h.y+.065,h.z),.098,.108,30);o.unaz('Head','baker',V(0,h.y-.083,h.z),.099,.009);o.unaz('Head','baker',V(0,h.y+.065,h.z),.109,.009);{const g=new T.SphereGeometry(.108,26,10,0,Math.PI*2,0,Math.PI/2);g.scale(1,.55,1);g.translate(0,h.y+.065,h.z);o.vë('Head','gize',g)}o.seg('Head','baker',V(0,h.y+.12,h.z),V(0,h.y+.138,h.z),.012,.008,12);o.top('Head','baker',V(0,h.y+.148,h.z),.017);
  const z1=V(0,0,1),fz=h.z+.100;o.seg('Head','baker',V(0,h.y+.012,fz-.022),V(0,h.y+.012,fz+.020),.062,.056,30);{const g=new T.SphereGeometry(.050,22,14);g.scale(1,1,.36);g.translate(0,h.y+.012,fz+.018);o.vë('Head','xham',g)}for(let i=0;i<8;i++){const a=i/8*Math.PI*2;o.top('Head','gize',V(Math.sin(a)*.057,h.y+.012+Math.cos(a)*.057,fz+.018),.0055)}for(const s of[-1,1]){o.seg('Head','baker',V(s*.098,h.y,h.z),V(s*.130,h.y,h.z),.024,.018,14);
    // mustaqet prej teli bakri
    for(let i=0;i<4;i++)o.fije('Head','baker',[V(s*.006,h.y-.050+i*.003,fz+.012),V(s*.040,h.y-.054-i*.005,fz+.012),V(s*.078,h.y-.046-i*.003,fz-.012),V(s*(.100+i*.004),h.y-.024+i*.004,fz-.030)],.0034,10)}
  for(let i=0;i<3;i++)o.kuti('Head','prush',V(0,h.y-.068-i*.0085,fz+.001),.052-i*.010,.0042,.010);
  // gjymtyrët: tuba sobe me unaza bakri dhe nyje të rrumbullakëta
  for(const s of['L_','R_']){const e=s=='L_'?1:-1,A=['UpperArm','Forearm','Hand','Thigh','Calf','Foot','Toe0'].map(n=>at(s+n)),[ua,fa,ha,th,ca,fo,to]=A,m=(a,b,u)=>a.clone().lerp(b,u);
    o.top(s+'UpperArm','jesh',ua.clone().add(V(e*.012,.012,0)),.082,.92,1);o.unaz(s+'UpperArm','baker',m(ua,fa,.24),.052,.007,fa.clone().sub(ua));o.seg(s+'UpperArm','gize',ua,m(ua,fa,.93),.048,.041);
    o.top(s+'Forearm','baker',fa,.046);o.seg(s+'Forearm','jesh',m(fa,ha,.12),m(fa,ha,.86),.052,.043,18);for(const u of[.14,.84])o.unaz(s+'Forearm','baker',m(fa,ha,u),u<.5?.053:.045,.006,ha.clone().sub(fa));o.seg(s+'Forearm','gize',m(fa,ha,.8),ha,.032,.030);
    const kn=at(s+'Finger2');o.seg(s+'Hand','gize',ha,m(ha,kn,.45),.030,.036,12);for(let k=1;k<5;k++){const q=at(s+'Finger'+k);o.seg(s+'Hand','gize',m(ha,q,.30),q,.0135,.0125,10);o.top(s+'Hand','baker',q,.0125)}o.seg(s+'Hand','gize',m(ha,at(s+'Finger0'),.15),at(s+'Finger0'),.016,.014,10);
    o.top(s+'Thigh','jesh',m(th,ca,.10),.0785,.75,1);o.seg(s+'Thigh','jesh',m(th,ca,.10),m(th,ca,.84),.078,.062,20);o.unaz(s+'Thigh','baker',m(th,ca,.82),.064,.007,ca.clone().sub(th));o.top(s+'Calf','gize',ca,.056);o.top(s+'Calf','baker',ca.clone().add(V(0,0,.042)),.028);o.seg(s+'Calf','gize',m(ca,fo,.08),m(ca,fo,.95),.058,.046,18);for(const u of[.22,.55,.86])o.unaz(s+'Calf','baker',m(ca,fo,u),.058-.010*u,.0055,fo.clone().sub(ca));
    o.top(s+'Foot','gize',V(fo.x,.058,fo.z+.010),.060,.92,1.15);o.kuti(s+'Foot','gize',V(fo.x+(to.x-fo.x)*.5,.030,fo.z+.065),.105,.052,.20);o.top(s+'Toe0','jesh',V(to.x,.034,to.z+.012),.056,.60,1.1)}
  gishtat(o,(s,k,N,P)=>{for(let j=0;j<3;j++){const r=[.0125,.0112,.0098][j]*(k?1:1.12);o.seg(N[j],'gize',P[j],P[j].clone().lerp(P[j+1],.96),r,r*.92,10);if(j)o.top(N[j],'baker',P[j],r*1.10)}o.top(N[2],'gize',P[3],.0095)});
  o.mbaro();p.breath=.4;p.leshon=0;p.eyeOn=null;
  // ---- çiftja: origjina te doreza, gryka kah +z
  const g=new T.Group(),dru=new T.MeshStandardMaterial({color:'#5d3218',roughness:.45}),hek=new T.MeshStandardMaterial({color:'#2b2f34',roughness:.30,metalness:.85}),bk=new T.MeshStandardMaterial({color:'#b98a4a',roughness:.35,metalness:.85}),GL=[];p.mats.push(dru,hek,bk);
  const add=(q,m,x=0,y=0,z=0,G=g)=>{GL.push(q);q.translate(x,y,z);const e=new T.Mesh(q,m);e.castShadow=true;e.frustumCulled=false;G.add(e);return e},cy=(r0,r1,l,n=16)=>new T.CylinderGeometry(r1,r0,l,n).rotateX(Math.PI/2);
  for(const s of[-1,1]){add(cy(.0125,.0115,.58),hek,s*.0125,.030,.37);add(cy(.0085,.0085,.004),new T.MeshBasicMaterial({color:'#000'}),s*.0125,.030,.661);add(new T.BoxGeometry(.007,.022,.010),hek,s*.012,.052,.030)}
  add(new T.BoxGeometry(.006,.005,.56),hek,0,.043,.37);add(new T.BoxGeometry(.044,.046,.115),bk,0,.022,.045);add(new T.CylinderGeometry(.021,.024,.22,14).rotateX(Math.PI/2),dru,0,.012,.215);add(new T.TorusGeometry(.021,.0032,6,16).rotateY(Math.PI/2),bk,0,-.010,.045);
  {const sh=new T.Shape();sh.moveTo(.02,.040);sh.lineTo(-.06,.022);sh.quadraticCurveTo(-.20,.020,-.325,.010);sh.lineTo(-.320,-.118);sh.quadraticCurveTo(-.17,-.062,-.075,-.030);sh.quadraticCurveTo(-.02,-.012,.02,-.002);const e=new T.ExtrudeGeometry(sh,{depth:.022,bevelEnabled:true,bevelSize:.007,bevelThickness:.009,bevelSegments:3,curveSegments:8});e.translate(0,0,-.011);e.rotateY(-Math.PI/2);add(e,dru);add(new T.BoxGeometry(.040,.135,.008),hek,0,-.054,-.330)}
  p.root.add(g);
  // ---- kutia e çiftelisë: trup si pikë uji, qafë e gjatë; kapaku hapet
  const K=new T.Group(),lek=new T.MeshStandardMaterial({color:'#4b1d18',roughness:.55}),kad=new T.MeshStandardMaterial({color:'#8c7a4a',roughness:.95});p.mats.push(lek,kad);const pike=w=>{const q=new T.Shape();q.moveTo(-.40,0);q.bezierCurveTo(-.40,.135,-.20,.150,-.06,.062);q.lineTo(.52,.050);q.lineTo(.56,.030);q.lineTo(.56,-.030);q.lineTo(.52,-.050);q.lineTo(-.06,-.062);q.bezierCurveTo(-.20,-.150,-.40,-.135,-.40,0);const e=new T.ExtrudeGeometry(q,{depth:w,bevelEnabled:true,bevelSize:.006,bevelThickness:.006,bevelSegments:2,curveSegments:14});return e};
  add(pike(.050),lek,0,0,-.060,K);add(pike(.004),kad,0,0,-.004,K).scale.set(.95,.9,1);const kp=new T.Group();kp.position.set(0,-.10,.004);K.add(kp);add(pike(.028),lek,0,.10,.004,kp);for(const x of[-.22,.12,.40])add(new T.BoxGeometry(.030,.034,.052),bk,x,x<0?.128:.055,-.006,K);add(new T.TorusGeometry(.045,.007,8,16,Math.PI),lek,0,.060,-.01,K);p.root.add(K);
  // ---- pozat e çiftes në hapësirën e trupit: vendi, kah gryka, lart
  const D=duart(p),[L,R]=D,u0=R.u0,cam=V(),PZ={shpine:{b:'Spine2',c:V(-.02,c.y-.02,c.z-.215),d:V(-.42,.90,-.02),u:V(0,0,-1)},gati:{c:V(-.15,c.y-.19,.27),d:V(.62,.60,.42),u:V(-.4,.75,-.3)},ngrit:{c:V(-.17,c.y-.02,.32),d:V(.22,.92,.30),u:V(-.1,.2,-1)},kuti:{c:V(-.08,c.y-.17,.36),d:V(-1,0,0),u:V(0,1,0)},shenjo:{c:V(-.115,u0.y-.030,.215),d:V(0,0,1),u:V(0,1,0)}};
  const bsG=(d,u)=>{const z=d.clone().normalize(),x=V().crossVectors(u,z).normalize();return Q().setFromRotationMatrix(new T.Matrix4().makeBasis(x,V().crossVectors(z,x),z))};for(const k in PZ)PZ[k].q=bsG(PZ[k].d,PZ[k].u);
  const m4=new T.Matrix4(),q1=Q(),a=V(),st={k:'shpine',u:1,du:.5,p0:V(),q0:Q(),tg:V(),kick:0,ku:'jo'},gp=V(),gq=Q();
  const GR={c:V(),F:V(),N:V(),pole:V(-.75,-.65,-.25),g:'pal',fg:'kapGrep',wp:()=>g.localToWorld(a.set(-.012,-.012,-.030))},GL_={c:V(),F:V(),N:V(),pole:V(.55,-.85,-.1),g:'pal',fg:'kapGrep',wp:()=>g.localToWorld(a.set(.004,-.022,.215))};
  for(const x of D)x.GI.kapGrep=[[.10,.20,.25,.20,.45],[.55,.75,.45,.02],[.60,.80,.48,0],[.64,.82,.48,0],[.68,.82,.48,-.02]];
  const QET={vetGishtat:1,fg:'qete'},DOR={vetGishtat:1,fg:'kuti'};let kT=0,kO=0,dal=0;
  D.mes.push(dt=>{st.u=Math.min(1,st.u+dt/st.du);const z=PZ[st.k],u=ss(0,1,st.u);
    if(st.k=='shenjo'){a.copy(st.tg);p.root.worldToLocal(a).sub(z.c);z.q.copy(bsG(a,Y))}
    if(z.b){m4.multiplyMatrices(p.b[z.b].matrixWorld,p.sk.boneInverses[p.bones.indexOf(p.b[z.b])]).premultiply(q_.copy(p.root.matrixWorld).invert());a.copy(z.c).applyMatrix4(m4);q1.setFromRotationMatrix(m4).multiply(z.q)}else{a.copy(z.c);q1.copy(z.q)}
    gp.lerpVectors(st.p0,a,u);gp.z+=Math.sin(Math.PI*u)*(st.hark||0);gq.slerpQuaternions(st.q0,q1,u);st.kick*=Math.exp(-dt*9);g.position.copy(gp);g.quaternion.copy(gq);if(st.kick>.002){g.translateZ(-.075*st.kick);g.rotateX(-.30*st.kick)}
    // kutia: në dorën e majtë duke ecur, para gjoksit kur hapet
    if(st.ku=='dore'||st.ku=='gjoks'){kT=cl(kT+(st.ku=='gjoks'?dt:-dt)/.7,0,1);kO=cl(kO+(st.hapur?dt:-dt)/.45,0,1);const w=ss(0,1,kT);L.grup.localToWorld(a.copy(L.pal));p.root.worldToLocal(a);a.y-=.095;K.position.copy(a).lerp(V(-.03,c.y-.17,.36),w);K.quaternion.copy(Q().setFromAxisAngle(Y,-Math.PI/2)).slerp(bsG(V(0,.80,.60),V(0,.6,-.8)).multiply(Q().setFromAxisAngle(V(0,0,1),Math.PI)),w);kp.rotation.x=1.9*ss(0,1,kO)}
    p.root.updateMatrixWorld(true);for(const[k,F,N]of[[GR,V(.10,-.35,.93),V(1,0,0)],[GL_,V(-.90,.10,.42),V(0,1,0)]]){k.F.copy(F).applyQuaternion(g.quaternion).normalize();k.N.copy(N).applyQuaternion(g.quaternion).normalize()}});const q_=new T.Matrix4();
  const ft=flakaTymi(p.root.parent);
  // shkrepja: shkëndia te gryka; tymi i oxhakut e i çiftes
  const xf=new T.Mesh(new T.PlaneGeometry(.42,.42),new T.ShaderMaterial({transparent:true,depthWrite:false,blending:T.AdditiveBlending,uniforms:{k:{value:0},s:{value:0}},vertexShader:'varying vec2 u;void main(){u=uv*2.-1.;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}',fragmentShader:'uniform float k,s;varying vec2 u;void main(){float r=length(u),a=atan(u.y,u.x),q=.45+.35*sin(a*5.+s)*sin(a*3.-s*2.);float f=smoothstep(q+.35,0.,r);gl_FragColor=vec4(vec3(7.,3.2,.8)*f*f*k*step(r,1.),1.);}'}));xf.visible=false;xf.frustumCulled=false;xf.renderOrder=7;p.root.parent.add(xf);
  let tt=0,tn=.5,fk=0;const w1=V(),w2=V();
  D.pas.push(dt=>{tt+=dt;let v=0;if(p.sp)for(let i=1;i<14;i++)v=Math.max(v,p.vis[i]);prush.emissiveIntensity=1.1+.35*Math.sin(tt*2.3)*Math.sin(tt*5.1)+3.2*v;xham.emissiveIntensity=1.2+(p.zgjuar?1.6:0)+.6*v;
    if((tn-=dt)<0){tn=rnd(.28,.45);w1.copy(ox);w1.y+=.19;m4.multiplyMatrices(p.b.Spine2.matrixWorld,p.sk.boneInverses[p.bones.indexOf(p.b.Spine2)]);ft.fryj(w1.applyMatrix4(m4),V(0,.16,0),1,.020,.16,.03,1.5)}
    fk*=Math.exp(-dt*26);xf.visible=fk>.02;xf.material.uniforms.k.value=fk;if(ft.cam){ft.frame(dt,ft.cam,tt);xf.quaternion.copy(ft.cam.quaternion)}});
  Object.assign(PZ.kuti,{});g.visible=true;K.visible=false;
  p.cf={g,K,st,
    cam(c){ft.cam=c},
    poz(k,du=.5,hark=0){if(k==st.k&&st.u>=1&&k!='shenjo')return;st.p0.copy(g.position);st.q0.copy(g.quaternion);st.k=k;st.u=0;st.du=du;st.hark=hark},
    kap(du=.35){R.shko(GR,du);L.shko(GL_,du+.05)},lesho(du=.5){R.shko(QET,du);L.shko(QET,du)},
    kutia(k){st.ku=k;K.visible=k!='jo';if(k=='dore'){kT=0;g.visible=false;L.shko(DOR,.2)}if(k=='gjoks'){L.shko({c:V(.16,c.y-.275,.345),F:V(-.72,-.06,.68).normalize(),N:V(-.10,.98,.10).normalize(),pole:V(.6,-.8,-.1),g:'pal',fg:'qete'},.6)}},
    hap(){st.hapur=1},
    // dora e djathtë hyn në kuti, e kap çiften dhe e nxjerr përpjetë; kutia bie në dysheme
    nxjerr(){st.k='kuti';st.u=1;g.visible=true;R.shko(GR,.45)},
    hidhe(sk){sk.attach(K);st.ku='rrëzuar';K.userData.v=0;L.shko(GL_,.35);dal=1},
    bjer(dt){if(st.ku!='rrëzuar')return 0;const k=K.userData;if(K.position.y<=.07){K.position.y=.07;return 1}k.v+=9.8*dt;K.position.y=Math.max(.07,K.position.y-k.v*dt);const u=cl(1-(K.position.y-.07)/.9,0,1);K.quaternion.slerp(Q().setFromEuler(new T.Euler(-Math.PI/2,0,.5)),u*.35);return 0},
    larg(){K.removeFromParent();st.ku='jo'},
    shenjo(tg){st.tg.copy(tg);if(st.k!='shenjo')this.poz('shenjo',.42)},
    gryka(o){g.updateMatrixWorld(true);return g.localToWorld(o.set(0,.030,.70))},
    shkrep(){st.kick=1;fk=1;this.gryka(w1);xf.position.copy(w1);xf.material.uniforms.s.value=rnd(0,9);g.getWorldQuaternion(q1);w2.set(0,.15,1).applyQuaternion(q1).multiplyScalar(1.1);ft.fryj(w1,w2,7,.040,.30,.45,1.5)}};
  {const z=PZ.shpine;st.p0.copy(z.c);st.q0.copy(z.q);g.position.copy(z.c);g.quaternion.copy(z.q)}
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone){GL.forEach(q=>q.dispose());K.removeFromParent();ft.liro();xf.removeFromParent();xf.geometry.dispose();xf.material.dispose()}d0()};return p}

// ================= KABLLORI
export function kabllori(p){
  const o=punishte(p),{at}=o;o.mat('zi',{color:'#15171a',roughness:.50});o.mat('kuq',{color:'#6d1c16',roughness:.50});o.mat('verdh',{color:'#8a6a1c',roughness:.55});o.mat('celik',{color:'#7c8287',roughness:.35,metalness:.85});const llm=o.mat('llambe',{color:'#5a4a2a',emissive:'#ffd58a',emissiveIntensity:7,roughness:.2});
  const NG=['zi','zi','celik','zi','kuq','verdh','zi','celik'];
  // tufë kabllosh të përdredhura nga a te b
  const tufe=(bn,a,b,n,r0,r1,w,lak=0)=>{const d=b.clone().sub(a),x=V().crossVectors(d,Math.abs(d.y)>Math.abs(d.x)?V(0,0,1):Y).normalize(),z=V().crossVectors(x,d).normalize(),pr=rnd(2,4)*(Math.random()<.5?-1:1);for(let i=0;i<n;i++){const f0=i/n*Math.PI*2+rnd(-.3,.3),P=[],l=rnd(.6,1.15);for(let k=0;k<=7;k++){const t=k/7,f=f0+t*pr,r=(r0+(r1-r0)*t)*l*(1+.25*Math.sin(t*9+i))+lak*Math.sin(Math.PI*t)*(i%3==0?1:.2);P.push(a.clone().addScaledVector(d,t).addScaledVector(x,Math.cos(f)*r).addScaledVector(z,Math.sin(f)*r))}o.fije(bn,NG[(i+(Math.random()*3|0))%8],P,w*rnd(.75,1.25),16)}};
  const pel=at('Pelvis'),s1=at('Spine1'),s2=at('Spine2'),nk=at('Neck'),hd=at('Head'),up=V(0,.04,0);
  tufe('Pelvis',pel.clone().add(V(0,-.09,0)),s1.clone().add(up),13,.115,.075,.012,.03);tufe('Spine1',s1.clone().sub(up),s2.clone().add(up),12,.075,.115,.012,.03);tufe('Spine2',s2.clone().sub(up),nk,16,.125,.065,.013,.05);tufe('Neck',nk.clone().sub(up),hd.clone().add(V(0,.03,.01)),8,.045,.030,.010);
  for(const s of['L_','R_']){const e=s=='L_'?1:-1,q=n=>at(s+n);tufe('Spine2',V(0,nk.y-.03,nk.z),q('UpperArm'),8,.050,.050,.012,.02);tufe(s+'UpperArm',q('UpperArm'),q('Forearm'),9,.046,.034,.011,.02);tufe(s+'Forearm',q('Forearm'),q('Hand'),9,.036,.026,.010,.02);for(let k=0;k<5;k++)tufe(s+'Hand',q('Hand'),q('Finger'+k),2,.010,.004,.0065);
    tufe(s+'Thigh',V(e*.05,pel.y-.02,pel.z),q('Calf'),11,.066,.044,.013,.02);tufe(s+'Calf',q('Calf'),q('Foot'),10,.044,.030,.012,.02);tufe(s+'Foot',q('Foot'),q('Toe0').add(V(0,.01,.09)),7,.034,.022,.012);o.unaz(s+'Forearm','celik',q('Forearm').lerp(q('Hand'),.55),.040,.007,q('Hand').sub(q('Forearm')));
    // skaje të këputura që varen
    for(let i=0;i<4;i++){const a=q(i<2?'UpperArm':'Forearm').add(V(e*.02,0,-.02)),l=rnd(.16,.40);o.fije(s+(i<2?'UpperArm':'Forearm'),NG[i+1],[a,a.clone().add(V(e*rnd(.03,.08),-l*.3,rnd(-.08,.02))),a.clone().add(V(e*rnd(.02,.09),-l*.7,rnd(-.10,.05))),a.clone().add(V(e*rnd(0,.10),-l,rnd(-.06,.08)))],.0065)}}
  for(let i=0;i<9;i++){const a=V(rnd(-.12,.12),s2.y+rnd(-.05,.12),s2.z-.09),l=rnd(.35,.85);o.fije('Spine2',NG[i%8],[a,a.clone().add(V(rnd(-.08,.08),.05,-.08)),a.clone().add(V(rnd(-.15,.15),-l*.5,-.12)),a.clone().add(V(rnd(-.2,.2),-l,rnd(-.16,-.02)))],.0085)}
  // gishtat: grepa çeliku
  gishtat(o,(s,k,N,P)=>{for(let j=0;j<2;j++)o.seg(N[j],'celik',P[j],P[j+1],.0085-.0012*j,.0078-.0012*j,8);const d=P[3].clone().sub(P[2]),n=V(0,-1,0).addScaledVector(d,-V(0,-1,0).dot(d)/d.lengthSq()).normalize();o.fije(N[2],'celik',[P[2],P[2].clone().addScaledVector(d,.8),P[2].clone().addScaledVector(d,1.6).addScaledVector(n,.012),P[2].clone().addScaledVector(d,1.9).addScaledVector(n,.036)],.0058,10);o.top(N[2],'celik',P[2].clone().addScaledVector(d,1.9).addScaledVector(n,.038),.0058)});
  // koka: llambë në kafaz teli
  const h=V(0,hd.y+.105,hd.z+.03);o.seg('Head','celik',V(0,h.y-.095,h.z),V(0,h.y-.055,h.z),.040,.046,18);for(let i=0;i<3;i++)o.unaz('Head','celik',V(0,h.y-.088+i*.014,h.z),.044,.004);o.top('Head','llambe',h,.062,1.15);const kf=[];for(let i=0;i<7;i++){const a=i/7*Math.PI*2,x=Math.sin(a),z=Math.cos(a);o.fije('Head','celik',[V(x*.046,h.y-.06,h.z+z*.046),V(x*.100,h.y-.01,h.z+z*.100),V(x*.088,h.y+.075,h.z+z*.088),V(0,h.y+.125,h.z)],.0044,14)}for(const[y,r]of[[-.01,.100],[.055,.095]])o.unaz('Head','celik',V(0,h.y+y,h.z),r,.004);
  for(let i=0;i<8;i++){const a=rnd(0,6.3),l=rnd(.10,.26);o.fije('Head',NG[i%8],[V(0,h.y+.12,h.z),V(Math.sin(a)*.05,h.y+.17,h.z+Math.cos(a)*.05-.02),V(Math.sin(a)*.12,h.y+.13,h.z+Math.cos(a)*.10-.05),V(Math.sin(a)*.15,h.y+.13-l,h.z+Math.cos(a)*.10-.07)],.0062)}
  const M=o.mbaro(),bulb=M['Head|llambe'],hG=bulb.parent;p.root.scale.setScalar(1.05);
  // copat e xhamit
  const n=46,pos=new Float32Array(n*9),VV=[],cg=new T.BufferGeometry();cg.setAttribute('position',new T.BufferAttribute(pos,3));const cm=new T.MeshBasicMaterial({color:'#ffe2ac',side:T.DoubleSide}),cp=new T.Mesh(cg,cm);cp.visible=false;cp.frustumCulled=false;p.root.parent.add(cp);
  const w=V();let tt=0,g1=1;p.llamba={k:1,pos:v=>hG.localToWorld(v.copy(h)),
    plas(dir){this.k=0;bulb.visible=false;this.pos(w);cp.visible=true;for(let i=0;i<n;i++)VV[i]={p:w.clone().add(V(rnd(-.05,.05),rnd(-.05,.05),rnd(-.05,.05))),v:V(rnd(-1.4,1.4),rnd(-.3,2.2),rnd(-2.6,.9)).addScaledVector(dir,.8),a:rnd(0,6),w:rnd(-14,14),s:rnd(.006,.018)};tt=0}};
  const up_=p.update.bind(p);p.update=(dt,c)=>{up_(dt,c);tt+=dt;const L=p.llamba;g1+=((Math.random()<.07?.35:1)-g1)*Math.min(1,dt*20);llm.emissiveIntensity=7*L.k*g1;L.dr=L.k*g1;
    if(cp.visible){for(let i=0;i<n;i++){const q=VV[i];q.v.y-=9.8*dt;q.p.addScaledVector(q.v,dt);if(q.p.y<.01){q.p.y=.01;q.v.multiplyScalar(.25);q.v.y=Math.abs(q.v.y);q.w*=.5}q.a+=q.w*dt;for(let k=0;k<3;k++){const a=q.a+k*2.2;pos[i*9+k*3]=q.p.x+Math.cos(a)*q.s;pos[i*9+k*3+1]=q.p.y+Math.sin(a)*q.s*(k==1?.4:1);pos[i*9+k*3+2]=q.p.z+Math.sin(a*1.3)*q.s}}cg.attributes.position.needsUpdate=true;cm.color.setScalar(cl(1.3-tt*.7,.10,1))}};
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone){cp.removeFromParent();cg.dispose();cm.dispose()}d0()};return p}
