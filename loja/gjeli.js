// Gjeli: lafsha, sqepi, mjekrat dhe puplat që i shtohen një zombi
import * as T from 'three';
const V=(x,y,z)=>new T.Vector3(x,y,z),rnd=(a,b)=>a+Math.random()*(b-a);
// grup në hapësirën e trupit që lëviz me kockën
export const onBone=(p,n)=>{const b=p.b[n],g=new T.Group();g.matrixAutoUpdate=false;g.matrix.copy(p.sk.boneInverses[p.bones.indexOf(b)]);b.add(g);return g};
export function gjeli(p){
  const hd=p.h.parts.find(q=>q.k=='head').g.attributes.position,geos=[],mats=[];
  // përmasat e kokës në pozën bazë
  let top=-9,nose=-9,ny=0;for(let i=0;i<hd.count;i++)if(Math.abs(hd.getX(i))<.02){top=Math.max(top,hd.getY(i));if(hd.getZ(i)>nose&&hd.getY(i)>1.4){nose=hd.getZ(i);ny=hd.getY(i)}}
  const mat=o=>{const m=new T.MeshStandardMaterial(o);mats.push(m);p.mats.push(m);return m};
  const flesh=mat({roughness:.5,side:T.DoubleSide,vertexColors:true}),horn=mat({roughness:.62,side:T.DoubleSide,vertexColors:true}),fe=mat({roughness:.95,side:T.DoubleSide,vertexColors:true});
  // pisllëk, gjak dhe të çara, të ngjyrosura në kulme
  const ns=(x,y,z)=>Math.sin(x*210+Math.sin(z*160)*2)*Math.sin(y*190+x*90)*Math.sin(z*230+y*70),paint=(g,f)=>{const P=g.attributes.position,C=new Float32Array(P.count*3);for(let i=0;i<P.count;i++)C.set(f(P.getX(i),P.getY(i),P.getZ(i)),i*3);g.setAttribute('color',new T.BufferAttribute(C,3));return g},mix=(a,b,k)=>a.map((v,i)=>v+(b[i]-v)*Math.max(0,Math.min(1,k)));
  const on=n=>onBone(p,n);
  const add=(g,geo,m)=>{geos.push(geo);const x=new T.Mesh(geo,m);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;g.add(x);return x};
  const H=on('Head'),J=on('MJaw');
  // lafsha: pesë dhëmbë mishi nga balli deri te zverku
  {const s=new T.Shape(),z0=nose-.045,L=.215,pk=[.05,.085,.1,.088,.06];s.moveTo(0,-.05);for(let i=0;i<5;i++){const a=i/5*L,b=(i+1)/5*L,h=pk[i],m=(a+b)/2+.012;s.quadraticCurveTo(a+.004,h*.7,m-.007,h);s.quadraticCurveTo(m+.008,h+.008,m+.012,h*.86);s.quadraticCurveTo(b,h*.5,b,.022)}s.lineTo(L,-.09);s.lineTo(0,-.05);
    const g=new T.ExtrudeGeometry(s,{depth:.010,bevelEnabled:true,bevelThickness:.008,bevelSize:.005,bevelSegments:3,curveSegments:8});g.translate(0,0,-.0035);g.rotateY(Math.PI/2);const P=g.attributes.position;for(let i=0;i<P.count;i++){const y=P.getY(i),z=P.getZ(i);P.setX(i,P.getX(i)+Math.sin(z*38)*.008*Math.max(0,y*10)+Math.max(0,y-.03)*.28)}g.computeVertexNormals();paint(g,(x,y,z)=>mix(mix([.17,.012,.01],[.035,.006,.008],y*11-.1),[.01,.004,.004],ns(x,y,z)*1.6));add(H,g,flesh).position.set(0,top-.014,z0)}
  // sqepi: gjysma e sipërme te koka, e poshtmja te nofulla
  const beak=(len,w,h,hook,up)=>{const g=new T.SphereGeometry(1,20,14,0,Math.PI*2,0,Math.PI/2);g.rotateX(Math.PI/2);const P=g.attributes.position;for(let i=0;i<P.count;i++){let x=P.getX(i),y=P.getY(i),z=P.getZ(i);const k=1-z*z*.55,t=Math.pow(1-z,.75);x*=w*(.25+.75*t)/Math.max(.35,k);y*=y*up>0?h*(.3+.7*t):h*.16;const n=ns(x,y,z*.1);P.setXYZ(i,x+n*.0012,y-hook*z*z*z+n*.0012,z*len)}g.computeVertexNormals();return paint(g,(x,y,z)=>{const t=z/len;return mix(mix(mix([.09,.008,.006],[.085,.052,.02],t*2.4-.2),[.008,.006,.005],(t-.4)*2.2),[.02,.008,.006],Math.sin(Math.atan2(y,x)*17+t*3)*.5+.1)})};
  add(H,beak(.112,.031,.034,.034,1),horn).position.set(0,ny-.012,nose-.036);
  add(J,beak(.076,.025,.018,.004,-1),horn).position.set(0,ny-.03,nose-.04);
  // mjekrat e kuqe
  for(const s of[-1,1]){const g=new T.SphereGeometry(1,14,14),P=g.attributes.position;for(let i=0;i<P.count;i++){const y=P.getY(i),k=.55+.45*(1-y)/2;P.setXYZ(i,P.getX(i)*.0085*k,y*.042,P.getZ(i)*.024*k*1.3)}g.computeVertexNormals();paint(g,(x,y,z)=>mix([.15,.01,.009],[.03,.004,.005],-y*14+ns(x,y,z)));const m=add(J,g,flesh);m.position.set(s*.015,ny-.1,nose-.038);m.rotation.z=s*.12}
  // puplat: e bardhë e pisët me skaj të zi, si pula e klipit
  const feathers=(g,L)=>{const pos=[],col=[],ix=[];for(const[o,d,out,len,w]of L){const b=pos.length/3,side=V().crossVectors(d,out).normalize(),tone=Math.random(),c0=tone<.42?[.025,.022,.02]:tone<.58?[.075,.008,.006]:[.2,.175,.135],N=6,spk=Math.random()*9;for(let i=0;i<=N;i++){const t=i/N,ww=w*Math.sin(Math.PI*Math.min(1,.18+t*.8))*(t>.98?.15:1),c=o.clone().addScaledVector(d,len*t).addScaledVector(out,len*(.10*Math.sin(t*3)-.16*t*t));for(const s of[-1,0,1]){const v=c.clone().addScaledVector(side,s*ww).addScaledVector(out,s?-.004:.002);pos.push(v.x,v.y,v.z);const dk=t>.74?.12:(Math.sin(t*22+spk)>.45?.3:1)*(s?.7:1);col.push(c0[0]*dk,c0[1]*dk,c0[2]*dk)}}for(let i=0;i<N;i++)for(let s=0;s<2;s++){const a=b+i*3+s;ix.push(a,a+3,a+1,a+1,a+3,a+4)}}const G=new T.BufferGeometry();G.setAttribute('position',new T.Float32BufferAttribute(pos,3));G.setAttribute('color',new T.Float32BufferAttribute(col,3));G.setIndex(ix);G.computeVertexNormals();add(g,G,fe)};
  const at=n=>V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b[n])].clone().invert());
  const nk=at('Neck'),ring=[];for(let r=0;r<5;r++)for(let i=0;i<26;i++){const a=(i+r*.5)/26*Math.PI*2+rnd(-.08,.08),x=Math.sin(a),z=Math.cos(a),R=.062+r*.021,out=V(x,.25,z).normalize(),d=V(x*.75,-1+r*.06,z*.55).normalize();ring.push([V(nk.x+x*R*1.12,nk.y+.075-r*.03,nk.z+.012+z*R),d,out,rnd(.07,.15)+r*.012,rnd(.009,.016)])}
  feathers(on('Neck'),ring);
  for(const s of['L_','R_'])for(const[A,B,n]of[['UpperArm','Forearm',34],['Forearm','Hand',30]]){const a=at(s+A),b=at(s+B),ax=b.clone().sub(a),l=ax.length();ax.normalize();const L=[];for(let i=0;i<n;i++){const t=.04+.9*i/n,q=rnd(-1.5,1.5),out=V(0,Math.cos(q)*.9+.1,Math.sin(q)-.25);out.addScaledVector(ax,-out.dot(ax)).normalize();L.push([a.clone().addScaledVector(ax,l*t).addScaledVector(out,A=='UpperArm'?.05:.036),ax.clone().multiplyScalar(.8).addScaledVector(out,.42).normalize(),out,rnd(.09,.15),rnd(.013,.021)])}feathers(on(s+A),L)}
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)geos.forEach(g=>g.dispose());d0()};
  return p}
