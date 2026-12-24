// Ngarkon modelet e njerëzve dhe i lëviz (three.js r128)
{
const T=THREE, texCache={}, dataCache={};
const TL=new T.TextureLoader();
function tex(n,srgb=true){
  if(!n) return null;
  const k=n+srgb; if(texCache[k]) return texCache[k];
  const t=TL.load('t/'+n+'.webp'); t.flipY=true; t.anisotropy=4; if(srgb) t.encoding=T.sRGBEncoding;
  return texCache[k]=t;
}
async function gunzip(b){
  const s=new Blob([b]).stream().pipeThrough(new DecompressionStream('gzip'));
  return new Response(s).arrayBuffer();
}
async function load(id){
  if(!dataCache[id]) dataCache[id]=(async()=>{
    const r=await fetch('m/'+id+'.txt'); if(!r.ok) throw Error(id+' '+r.status);
    const s=atob((await r.text()).trim()), u=new Uint8Array(s.length);
    for(let i=0;i<s.length;i++) u[i]=s.charCodeAt(i);
    const b=await gunzip(u), hl=new DataView(b).getUint32(0,true);
    const h=JSON.parse(new TextDecoder().decode(new Uint8Array(b,4,hl))), o=4+hl;
    for(const p of h.parts){
      const g=new T.BufferGeometry(), f=(a,n)=>{const x=new Float32Array(n*3);for(let i=0;i<n*3;i++)x[i]=a[i]/1000;return new T.BufferAttribute(x,3)};
      g.setAttribute('position',f(new Int16Array(b.slice(o+p.o_p,o+p.o_p+p.n*6)),p.n));
      g.setAttribute('normal',new T.BufferAttribute(new Int8Array(b,o+p.o_nn,p.n*4),4,true));
      g.setAttribute('uv',new T.BufferAttribute(new Uint16Array(b.slice(o+p.o_uv,o+p.o_uv+p.n*4)),2,true));
      g.setAttribute('skinIndex',new T.BufferAttribute(new Uint8Array(b,o+p.o_bi,p.n*4),4));
      g.setAttribute('skinWeight',new T.BufferAttribute(new Uint8Array(b,o+p.o_bw,p.n*4),4,true));
      g.setIndex(new T.BufferAttribute(new Uint16Array(b.slice(o+p.o_ix,o+p.o_ix+p.ni*2)),1));
      if(p.mo){g.morphAttributes.position=p.o_m.map(m=>f(new Int16Array(b.slice(o+m,o+m+p.n*6)),p.n));g.morphTargetsRelative=true}
      g.boundingSphere=new T.Sphere(new T.Vector3(0,0,0),40);
      p.g=g;
    }
    return h;
  })().catch(e=>{delete dataCache[id];throw e});
  return dataCache[id];
}
// lëkura lëshon pak dritë të kuqe në kufirin e hijes, si mishi i vërtetë
function flesh(m){
  m.onBeforeCompile=s=>{
    s.fragmentShader=s.fragmentShader.replace('#include <lights_physical_pars_fragment>',
      T.ShaderChunk.lights_physical_pars_fragment.replace('float dotNL = saturate( dot( geometry.normal, directLight.direction ) );',
      'float rawNL=dot(geometry.normal,directLight.direction);float dotNL=saturate(rawNL);')
      .replace('vec3 irradiance = dotNL * directLight.color;','vec3 wr=vec3(.34,.13,.09);vec3 irradiance=clamp((vec3(rawNL)+wr)/(1.+wr),0.,1.)*directLight.color;'));
  };
}
const V=()=>new T.Vector3(), qa=new T.Quaternion(), qb=new T.Quaternion(), va=V(), vb=V();
class Person{
  constructor(h,o={}){
    this.h=h;this.o=o;this.t=Math.random()*9;this.root=new T.Group();this.in=new T.Group();this.root.add(this.in);
    const s=.1*(o.scale||1);this.in.scale.set(s*(o.wide||1),s,s*(o.wide||1));this.in.position.y=-h.miny*s;
    const B=h.names.map((n,i)=>{const b=new T.Bone();b.name=n;const j=h.j[i],p=h.par[i];
      p<0?b.position.set(...j):b.position.set(j[0]-h.j[p][0],j[1]-h.j[p][1],j[2]-h.j[p][2]);return b});
    h.names.forEach((n,i)=>{if(h.par[i]>=0)B[h.par[i]].add(B[i])});
    this.b={};h.names.forEach((n,i)=>this.b[n]=B[i]);this.B=B;
    this.in.add(B[0]);this.in.updateMatrixWorld(true);
    const inv=h.j.map(j=>new T.Matrix4().makeTranslation(-j[0],-j[1],-j[2]));
    this.sk=new T.Skeleton(B,inv);
    this.len={};for(const s of['.L','.R'])for(const[a,c]of[['upperarm01','lowerarm01'],['lowerarm01','wrist'],['upperleg01','lowerleg01'],['lowerleg01','foot'],['wrist','finger2-1']])
      this.len[a+s]=this.b[c+s].position.clone().normalize();
    // krahë/gjymtyrë më të gjata se normalja
    if(o.arm)for(const s of['.L','.R']){this.b['lowerarm01'+s].position.multiplyScalar(o.arm);this.b['wrist'+s].position.multiplyScalar(o.arm);this.b['finger2-1'+s].position.multiplyScalar(1+(o.arm-1)*.6);this.b['finger2-2'+s].position.multiplyScalar(1+(o.arm-1)*1.6)}
    if(o.leg)for(const s of['.L','.R']){this.b['lowerleg01'+s].position.multiplyScalar(o.leg);this.b['foot'+s].position.multiplyScalar(o.leg)}
    if(o.neck){this.b.head.position.multiplyScalar(o.neck)}
    if(o.leg)this.legLift=(Math.abs(h.j[h.names.indexOf('upperleg01.L')][1]-h.j[h.names.indexOf('foot.L')][1]))*(o.leg-1);else this.legLift=0;
    this.rootY=B[0].position.y;
    this.meshes={};this.mats=[];
    for(const p of h.parts){
      const m=new T.MeshStandardMaterial({map:tex(p.t),roughness:.85,metalness:0,skinning:true,morphTargets:p.mo>0});
      if(p.nm){m.normalMap=tex(p.nm,false);m.normalScale.set(.9,.9)}
      if(p.k=='skin'){m.roughness=o.rough||.5;m.bumpMap=m.map;m.bumpScale=.01;flesh(m);m.color.set(o.skin||'#fff');m.envMapIntensity=.5}
      if(p.k=='eye'){m.roughness=.06;m.envMapIntensity=1.6;m.transparent=false;m.alphaTest=.3;if(o.eyes=='black'){m.map=null;m.color.set('#020202');m.roughness=.02}if(o.eyes=='white'){m.map=null;m.color.set('#cfcfc4');m.emissive.set('#3a3a34')}}
      if(p.k=='teeth'){m.roughness=.25;if(o.teeth)m.color.set(o.teeth)}
      if(p.k=='cloth'&&o.cloth)m.color.set(o.cloth);
      if(p.k=='shoe')m.roughness=.5;
      if(p.k=='hair'){m.alphaTest=.62;m.side=T.DoubleSide;m.roughness=.6}
      if(p.al==2){m.transparent=true;m.depthWrite=false;m.side=T.DoubleSide;m.color.set(p.k=='brow'?(o.brow||'#54402f'):'#111')}
      if(p.k=='cloth')m.side=T.DoubleSide;
      const x=new T.SkinnedMesh(p.g,m);x.frustumCulled=false;x.bind(this.sk,new T.Matrix4());
      x.castShadow=p.al!=2;x.receiveShadow=true;if(p.mo)x.morphTargetInfluences=[0,0,0];
      if(x.castShadow)x.customDepthMaterial=new T.MeshDepthMaterial({depthPacking:T.RGBADepthPacking,skinning:true,alphaTest:p.k=='hair'?.4:0,map:p.k=='hair'?m.map:null});
      if(p.k=='brow')x.renderOrder=1;if(p.k=='lash')x.renderOrder=2;
      this.in.add(x);this.meshes[p.k]=x;
      if(p.k=='hair'){const m2=m.clone();m2.transparent=true;m2.alphaTest=.03;m2.depthWrite=false;const y=new T.SkinnedMesh(p.g,m2);y.frustumCulled=false;y.bind(this.sk,new T.Matrix4());y.renderOrder=3;this.in.add(y);this.mats.push(m2)}this.mats.push(m);
    }
    this.fangs(o);
    this.face={grin:o.grin||0,scream:0,blink:0};this.look=V();this.lookOn=1;this.walk=0;this.tw=0;this.pose=o.pose||'stand';this.reach=0;this.tilt=o.tilt||0;this.jaw=o.jaw||0;
    this.nextBlink=1+Math.random()*3;this.stride=0;
  }
  fangs(o){
    if(!o.fangs)return;
    // dhëmbë të gjatë në nofullën e sipërme e të poshtme
    const h=this.h,c=h.parts.find(p=>p.k=='teeth').g;c.computeBoundingBox();const bb=c.boundingBox,mat=new T.MeshStandardMaterial({color:'#b9a680',roughness:.3});
    const hd=h.j[h.names.indexOf('head')],jw=h.j[h.names.indexOf('jaw')],mid=(bb.min.y+bb.max.y)/2,w=(bb.max.x-bb.min.x)/2;
    const mg=h.parts.find(p=>p.k=='teeth').g.morphAttributes.position[1],ps=h.parts.find(p=>p.k=='teeth').g.attributes.position;let sy=0,sz=0,ct=0;for(let i=0;i<ps.count;i++)if(ps.getY(i)<mid-.03){sy+=mg.getY(i);sz+=mg.getZ(i);ct++}
    this.fm=[];this.low=new T.Group();this.b.jaw.add(this.low);this.lowD=[sy/ct,sz/ct];
    for(const up of[1,0])for(let i=-6;i<=6;i++){
      const a=i/6*1.25,l=(.13+.11*Math.random())*o.fangs,g=new T.ConeGeometry(.026,l,5),m=new T.Mesh(g,mat);
      const x=Math.sin(a)*w*.92,z=bb.max.z-.02-(1-Math.cos(a))*w*1.25,y=mid+(up?.02:-.02),J=up?hd:jw;
      m.position.set(x-J[0],y+(up?-l*.42:l*.42)-J[1],z-J[2]);m.rotation.set((Math.random()-.5)*.35,0,(up?Math.PI:0)+(Math.random()-.5)*.4);
      (up?this.b.head:this.low).add(m);this.fm.push(m);m.visible=!o.hideFangs;
    }
  }
  // drejto kockën që fëmija i saj të shikojë nga d (në hapësirën e modelit)
  aim(n,d,par,k=1){qa.setFromUnitVectors(this.len[n],va.copy(d).normalize());qb.copy(par).invert();this.b[n].quaternion.slerp(qb.multiply(qa),k);return qa.clone()}
  update(dt,cam){
    this.t+=dt;const t=this.t,b=this.b,o=this.o,k=1-Math.exp(-dt*(o.fast||9)),id=new T.Quaternion();
    const br=o.still?0:Math.sin(t*1.6)*.5+.5,w=this.walk;
    this.stride+=dt*w*(o.pace||5.2);const s=Math.sin(this.stride),c=Math.cos(this.stride);
    const crawl=this.pose=='crawl',R=this.reach;
    // trupi
    const lean=(o.lean||0)+(crawl?1.35:0)+.03*w+R*.16;
    b.root.position.y=this.rootY+this.legLift-Math.abs(c)*.12*w+(crawl?-5.1+Math.abs(s)*.25:0);b.root.position.z=crawl?-3:0;
    const e=new T.Euler(lean,s*.07*w,Math.sin(t*.7)*.012+c*.02*w);b.root.quaternion.setFromEuler(e);const rq=b.root.quaternion.clone();
    b.spine03.rotation.set((o.hunch||0)+br*.012,-s*.05*w,0);b.spine01.rotation.set((o.hunch||0)-br*.02,-s*.06*w,0);
    const cq=rq.clone().multiply(b.spine03.quaternion).multiply(b.spine01.quaternion);
    for(const sd of['.L','.R']){
      const g=sd=='.L'?1:-1,x=b['upperarm01'+sd].getWorldPosition(vb),sx=this.len['upperarm01'+sd].x>0?1:-1,ph=s*g;
      let u,l,lg,ll;
      if(crawl){u=[sx*.55,-1,.55+ph*.55];l=[sx*.12,-1,.25+ph*.3];lg=[sx*.75,-.55,.62-ph*.45];ll=[sx*.1,-1,-.65-ph*.3]}
      else{
        u=[sx*(.16+(o.wideArm||0)),-1,.02+ph*.38*w];l=[sx*.03,-1,.16+Math.max(0,ph)*.45*w];
        lg=[sx*.07,-1,-ph*.42*w+.03];ll=[sx*.045,-1,-ph*.42*w-Math.max(0,c*g)*.62*w-.03];
      }
      if(R>0){const f=1-R;u=[u[0]*f+sx*.32*R,u[1]*f+(-.3+.08*Math.sin(t*7+g))*R,u[2]*f+R];l=[l[0]*f-sx*.05*R,l[1]*f+(-.02+.1*Math.sin(t*9+g))*R,l[2]*f+R]}
      const clq=cq.clone().multiply(b['clavicle'+sd].quaternion);
      const uq=this.aim('upperarm01'+sd,new T.Vector3(...u),clq,k);const lq=this.aim('lowerarm01'+sd,new T.Vector3(...l),uq,k);
      const hd=new T.Vector3(...l);if(R||crawl){hd.y+=crawl?.5:.25*R;hd.z+=crawl?1:0}
      this.aim('wrist'+sd,hd,lq,k);
      const cu=(o.claw||0)+R*.45;b['finger2-1'+sd].rotation.set(0,0,-sx*(.18-cu*.25));b['finger2-2'+sd].rotation.set(0,0,-sx*(.35+cu*.9));
      const kq=this.aim('upperleg01'+sd,new T.Vector3(...lg),rq,k);this.aim('lowerleg01'+sd,new T.Vector3(...ll),kq,k);
      const lw=qa.clone();b['foot'+sd].quaternion.copy(lw.invert());
    }
    // koka shikon lojtarin
    let yaw=0,pit=0;
    if(cam){b.head.getWorldPosition(va);vb.copy(cam).sub(va);const ry=this.root.rotation.y;yaw=Math.atan2(vb.x,vb.z)-ry;while(yaw>Math.PI)yaw-=6.283;while(yaw<-Math.PI)yaw+=6.283;pit=-Math.atan2(vb.y,Math.hypot(vb.x,vb.z));yaw=T.MathUtils.clamp(yaw,-1.1,1.1);pit=T.MathUtils.clamp(pit,-.7,.7)}
    const lo=this.lookOn,hy=yaw*.7*lo+(o.still?0:Math.sin(t*.53)*.06*(1-w)),hp=pit*.7*lo+(o.still?0:Math.sin(t*.81)*.025);
    const tw=o.twitch&&Math.sin(t*1.7)+Math.sin(t*2.9)>1.25?(Math.random()-.5)*.55:0;
    const tl=this.tilt+tw;
    const hq=new T.Quaternion().setFromEuler(new T.Euler(hp+(o.headUp||0),hy+tw*.5,tl,'YXZ'));
    const nq=new T.Quaternion().setFromEuler(new T.Euler(hp*.3+(crawl?-.2:0),hy*.3,tl*.35,'YXZ'));
    b.neck01.quaternion.copy(cq.clone().invert().multiply(nq));b.head.quaternion.copy(nq.clone().invert().multiply(hq));
    const ey=T.MathUtils.clamp(yaw-hy,-.45,.45),ep=T.MathUtils.clamp(pit-hp,-.3,.3),sac=o.still?0:Math.sin(Math.floor(t*1.3)*91.7)*.05;
    for(const sd of['.L','.R'])b['eye'+sd].rotation.set(ep*lo,ey*lo+sac,0);
    b.jaw.rotation.x=this.jaw+this.face.scream*(o.jawMax||.12);
    if(this.low)this.low.position.set(0,this.lowD[0]*.8*this.face.scream,this.lowD[1]*this.face.scream);
    // qepallat: krijesat nuk i mbyllin
    this.nextBlink-=dt;if(this.nextBlink<-.16)this.nextBlink=1.6+Math.random()*3.4;
    const bl=!o.noBlink&&this.nextBlink<0?Math.sin(-this.nextBlink/.16*Math.PI):0;
    for(const m of Object.values(this.meshes))if(m.morphTargetInfluences){const i=m.morphTargetInfluences;i[0]=this.face.grin;i[1]=this.face.scream+(this.talk?Math.max(0,Math.sin(t*13)*Math.sin(t*5.3))*.28:0);i[2]=bl}
  }
  dispose(){this.mats.forEach(m=>m.dispose());this.root.parent&&this.root.parent.remove(this.root)}
}
window.Chars={load,Person,make:async(id,o)=>new Person(await load(id),o),tex};
}
