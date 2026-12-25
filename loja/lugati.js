// Lugati: flokët e gjata, eshtrat nga shpina, kthetrat dhe sytë që i shtohen një zombi
import * as T from 'three';
const V=(x,y,z)=>new T.Vector3(x,y,z),rnd=(a,b)=>a+Math.random()*(b-a),cl=(x,a,b)=>x<a?a:x>b?b:x;
// grup në hapësirën e trupit që lëviz me kockën
export const onBone=(p,n)=>{const b=p.b[n],g=new T.Group();g.matrixAutoUpdate=false;g.matrix.copy(p.sk.boneInverses[p.bones.indexOf(b)]);b.add(g);return g};
export function lugati(p){
  const hd=p.h.parts.find(q=>q.k=='head').g.attributes,P=hd.position,N=hd.normal,geos=[];
  const mat=o=>{const m=new T.MeshStandardMaterial({side:T.DoubleSide,vertexColors:true,...o});p.mats.push(m);return m};
  const add=(g,geo,m)=>{geos.push(geo);const x=new T.Mesh(geo,m);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;g.add(x);return x};
  const at=n=>V().setFromMatrixPosition(p.sk.boneInverses[p.bones.indexOf(p.b[n])].clone().invert()),build=(pos,col,ix)=>{const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(pos,3));g.setAttribute('color',new T.Float32BufferAttribute(col,3));g.setIndex(ix);g.computeVertexNormals();return g};
  const hair=mat({roughness:.42}),bone=mat({roughness:.6}),claw=mat({roughness:.35});
  // forma e kokës: rrezja sipas këndit dhe lartësisë, që flokët të bien përreth e jo përmes saj
  let top=-9,z0=9,z1=-9;for(let i=0;i<P.count;i++)top=Math.max(top,P.getY(i));for(let i=0;i<P.count;i++)if(P.getY(i)>top-.13){z0=Math.min(z0,P.getZ(i));z1=Math.max(z1,P.getZ(i))}
  const zc=(z0+z1)/2,NA=28,R=new Map(),kb=(a,y)=>((Math.round(a/(Math.PI*2)*NA)+NA)%NA)*1000+Math.round((top-y)*100);
  for(let i=0;i<P.count;i++){const x=P.getX(i),z=P.getZ(i)-zc,k=kb(Math.atan2(x,z),P.getY(i));R.set(k,Math.max(R.get(k)||0,Math.hypot(x,z)))}
  const rad=(a,y)=>{let r=0;for(const d of[0,-.22,.22])for(const e of[0,.01,-.01])r=Math.max(r,R.get(kb(a+d,y+e))||0);return r};
  {const roots=[];for(let i=0;i<P.count;i++){const y=P.getY(i),f=P.getZ(i)-zc;if(y>top-(f>.03?.045:.085)&&N.getY(i)>-5000)roots.push(i)}
    const pos=[],col=[],ix=[];for(let s=0;s<560;s++){const i=roots[Math.random()*roots.length|0],x=P.getX(i),y0=P.getY(i),z=P.getZ(i)-zc;let a=Math.atan2(x,z)+rnd(-.12,.12);const front=Math.cos(a)>.55;if(front&&Math.random()<.66)a+=Math.sign(x||1)*.55;
      const L=front?rnd(.16,.34):rnd(.26,.46),M=20,w=rnd(.0016,.0042),lift=rnd(.003,.013),b=pos.length/3,c=Math.random()<.16?.075:.011,wv=rnd(0,6),r0=Math.hypot(x,z);let r=r0,y=y0;
      for(let k=0;k<=M;k++){const t=k/M,q=rad(a,y);r=Math.max(r*(y<top-.2?.997:1),q+lift*Math.min(1,.25+t*2.5)+.001);const aa=a+Math.sin(t*5+wv)*.05*t,ww=w*(1-t*.8)/Math.max(.06,r);for(const e of[-1,1]){const A=aa+e*ww;pos.push(Math.sin(A)*r,y,zc+Math.cos(A)*r);col.push(c,c*.86,c*.74)}if(k<M){const h=b+k*2;ix.push(h,h+1,h+2,h+2,h+1,h+3)}y-=y>top-.02?.0045:y>top-.06?.011:L/M*1.1}}
    add(onBone(p,'Head'),build(pos,col,ix),hair)}
  // gjemb eshtre i lakuar: trung i përgjakur, majë e thatë
  const spike=(o,d,up,len,w,m,c0,c1)=>{const pos=[],col=[],ix=[],M=12,K=8,sd=V().crossVectors(d,up).normalize(),c=o.clone(),dir=d.clone().normalize(),j=rnd(0,9);for(let i=0;i<=M;i++){const t=i/M,rr=w*Math.pow(1-t,.75)*(1+.22*Math.sin(t*17+j)*(1-t)),n=V().crossVectors(sd,dir).normalize();for(let k=0;k<K;k++){const a=k/K*Math.PI*2,q=c.clone().addScaledVector(sd,Math.cos(a)*rr).addScaledVector(n,Math.sin(a)*rr*.75);pos.push(q.x,q.y,q.z);const h=cl(t*2.6+Math.sin(a*2+i+j)*.25,0,1),e=1-t*.35;for(let v=0;v<3;v++)col.push((c0[v]+(c1[v]-c0[v])*h)*e)}if(i<M)for(let k=0;k<K;k++){const a=i*K+k,b=i*K+(k+1)%K;ix.push(a,b,a+K,a+K,b,b+K)}dir.addScaledVector(up,1.5/M).normalize();c.addScaledVector(dir,len/M)}return build(pos,col,ix)};
  const blood=[.09,.006,.005],ivory=[.3,.25,.17];
  {const g=onBone(p,'Spine2'),s2=at('Spine2'),nk=at('Neck'),h=nk.y-s2.y;for(const s of[-1,1])for(let i=0;i<5;i++){const y=nk.y-.01-i*h*.42,o=V(s*(.045+.022*i),y,nk.z-.045-.012*Math.sin(i));add(g,spike(o,V(s*(.5+i*.22),.55-i*.2,-.75),V(s*.12,.62,.42-i*.05),rnd(.92,1.08)*[.30,.38,.36,.29,.2][i],.0165-.0012*i,bone,blood,ivory),bone)}}
  // kthetra në majat e gishtave
  for(const s of['L_','R_'])for(const n of p.h.names.filter(n=>n.startsWith(s+'Finger')&&!p.h.names.some(m=>m!=n&&m.startsWith(n)))){const b=p.b[n],a=at(n),q=at(b.parent.name),d=a.clone().sub(q).normalize();add(onBone(p,n),spike(a.clone().addScaledVector(d,.012),d,V(0,-.25,.12),n.startsWith(s+'Finger0')?.045:.075,.0062,claw,[.05,.012,.01],[.012,.01,.009]),claw)}
  // sytë
  const e=p.mesh.eye?.material;if(e){e.emissive=new T.Color('#ff3a10');e.emissiveIntensity=3}
  p.root.scale.setScalar(1.09);
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)geos.forEach(g=>g.dispose());d0()};
  return p}
