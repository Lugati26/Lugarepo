// Njerëzit: gjeometri, lëkurë, sy, mimikë, lëvizje
import * as T from 'three';
export const BASE=new URL('.',import.meta.url).href,U=u=>{const v=window.VER?.[u];return BASE+u+(v?'?v='+v:'')};
const texC=new Map();
// shkarkim që nuk ngec: po s'erdhi asgjë 20 sekonda ndalet dhe provohet prapë, me pushim gjithnjë më të gjatë. k: text, json, blob, arrayBuffer
export const marr=async(u,k='text',n=3)=>{for(let i=0;;i++){const a=new AbortController();let t;const rri=()=>{clearTimeout(t);t=setTimeout(()=>a.abort(),2e4)};try{rri();const r=await fetch(U(u),{signal:a.signal});if(!r.ok)throw Error(u+' '+r.status);if(!r.body)return await r[k]();const R=r.body.getReader(),L=[];for(let q;rri(),!(q=await R.read()).done;)L.push(q.value);const b=new Blob(L,{type:r.headers.get('content-type')||''});return k=='blob'?b:k=='json'?JSON.parse(await b.text()):await b[k]()}catch(e){if(i>=n)throw e;await new Promise(o=>setTimeout(o,700*2**i))}finally{clearTimeout(t)}}};
export const foto=async(u,n)=>{const q=URL.createObjectURL(await marr(u,'blob',n)),hap=x=>new Promise((ok,no)=>{const m=new Image();m.onload=()=>ok(m);m.onerror=()=>no(Error(u));m.src=x});try{return await hap(q).catch(()=>hap(U(u)))}finally{setTimeout(()=>URL.revokeObjectURL(q),2e4)}};
export function tex(u,srgb=false,an=4){const k=u+srgb;let t=texC.get(k);if(!t){t=new T.Texture();const merre=()=>foto(u).then(i=>{if(Q.low&&i.width>512){const c=document.createElement('canvas');c.width=i.width>>1;c.height=i.height>>1;c.getContext('2d').drawImage(i,0,0,c.width,c.height);i=c}t.err=0;t.image=i;t.needsUpdate=true}).catch(()=>{t.err=1;if(texC.get(k)===t)texC.delete(k);setTimeout(merre,6e3)});merre();t.flipY=true;t.anisotropy=an;if(srgb)t.colorSpace=T.SRGBColorSpace;texC.set(k,t);t.uses=0}return t}
export const Q={low:false};const cT=new Map();
// v: figurë që shihet nga larg (fundi i lojës me krejt njerëzit): teksturat ngarkohen më të vogla
export function ctex(u,srgb=false,an=4,v=0){const ck=v?u+'|v':u;let t=cT.get(ck);if(t){t.uses++;return t}t=new T.Texture();t.flipY=false;t.anisotropy=an;t.uses=1;if(srgb)t.colorSpace=T.SRGBColorSpace;cT.set(ck,t);t.userData={u:ck};
  t.ready=(async()=>{let b=PK.get(u);try{if(!b)b=await marr(u,'blob',2);const o={premultiplyAlpha:'none',colorSpaceConversion:'none'};if(v||Q.low)o.resizeWidth=/_jakne\.webp/.test(u)?1024:v?Q.low&&/_[nr]\.webp/.test(u)?256:512:/_head\.webp|inf_[ab]/.test(u)?1024:512,o.resizeQuality='high';t.image=await createImageBitmap(b,o)}catch(e){t.image=await new Promise((ok,no)=>{const i=new Image(),q=b&&URL.createObjectURL(b);i.onload=()=>{ok(i);q&&setTimeout(()=>URL.revokeObjectURL(q),2e4)};i.onerror=no;i.src=q||U(u)})}if(t.uses<=0){t.image?.close?.();t.image=null;return}t.needsUpdate=true})();t.ready.catch(()=>{});
  // sapo fotoja hyn në kartelën grafike, kopja e saj në memorie nuk duhet më
  t.onUpdate=()=>{const i=t.image;t.onUpdate=null;if(i?.close){t.image={width:i.width,height:i.height};i.close()}};return t}
export const texList=(h,id)=>h.parts.flatMap(({k})=>k=='eye'?[]:k=='opacity'||k=='glasses'?[k]:[k,k+'_n',k+'_r']).map(x=>'t/'+id+'_'+x+'.webp');
export function dropTex(t){if(--t.uses<=0&&t.userData.u){cT.delete(t.userData.u);t.dispose();t.image?.close?.()}}
// një skedar për person: rreshti i parë gjeometria, pastaj teksturat e tij
const PK=new Map(),b64=x=>{if(Uint8Array.fromBase64)return Uint8Array.fromBase64(x);const a=atob(x),b=new Uint8Array(a.length);for(let i=0;i<a.length;i++)b[i]=a.charCodeAt(i);return b};
export const packed=u=>PK.has(u),unpack=id=>{for(const k of PK.keys())if(k.startsWith('t/'+id+'_'))PK.delete(k)};
export async function getBin(u){
  const L=(await marr(u)).trim().split('\n');for(let i=1;i<L.length;i++){const k=L[i].indexOf(':');PK.set('t/'+L[i].slice(0,k)+'.webp',new Blob([b64(L[i].slice(k+1))],{type:'image/webp'}));if(i%3==0)await 0}
  return new Response(new Blob([b64(L[0])]).stream().pipeThrough(new DecompressionStream('gzip'))).arrayBuffer();
}
export function parse(b){
  const hl=new DataView(b).getUint32(0,true),h=JSON.parse(new TextDecoder().decode(new Uint8Array(b,4,hl))),o=4+hl;
  for(const p of h.parts){
    const g=new T.BufferGeometry(),n=p.n,i16=(a,k)=>new Int16Array(b.slice(o+a,o+a+n*k*2)),P=new Float32Array(n*3),q=i16(p.p,3);for(let i=0;i<n*3;i++)P[i]=q[i]/10000; // metra
    g.setAttribute('position',new T.BufferAttribute(P,3));g.setAttribute('normal',new T.BufferAttribute(i16(p.nn,3),3,true));
    const U=new Float32Array(n*2),u=i16(p.uv,2);for(let i=0;i<n;i++){U[i*2]=u[i*2]/16000;U[i*2+1]=1-u[i*2+1]/16000}g.setAttribute('uv',new T.BufferAttribute(U,2));
    g.setAttribute('skinIndex',new T.BufferAttribute(new Uint8Array(b.slice(o+p.bi,o+p.bi+n*4)),4));g.setAttribute('skinWeight',new T.BufferAttribute(new Uint8Array(b.slice(o+p.bw,o+p.bw+n*4)),4,true));
    g.setIndex(new T.BufferAttribute(new Uint16Array(b.slice(o+p.ix,o+p.ix+p.ni*2)),1));
    if(p.m){g.morphAttributes.position=p.m.map(m=>{const F=new Float32Array(n*3);if(m){const a=new Int8Array(b,o+m[0],n*3),k=m[1]/12700;for(let i=0;i<n*3;i++)F[i]=a[i]*k}return new T.BufferAttribute(F,3)});g.morphTargetsRelative=true}
    p.g=g;
  }
  smooth(h);for(const p of h.parts)p.g.boundingSphere=new T.Sphere(new T.Vector3(0,1,0),3);
  return h;
}
// Nëndarje e lëmuar (Phong tessellation): silueta të rrumbullakëta pa e rritur shkarkimin
function smooth(h,L={head:1,body:1,opacity:1,eye:1,helmet:1,tools:0,equipment:1,glasses:0,stetoskop:0}){
  const lv=k=>L[k]??0;
  for(let pass=0;pass<2;pass++){
    const G=new Map(),key=(P,i)=>Math.round(P[i*3]*5e3)*73856093^Math.round(P[i*3+1]*5e3)*19349663^Math.round(P[i*3+2]*5e3)*83492791;
    for(const p of h.parts){if(p.k=='opacity')continue;const a=p.g.attributes,P=a.position.array,N=a.normal;for(let i=0;i<a.position.count;i++){const k=key(P,i);let n=G.get(k);if(!n)G.set(k,n=[0,0,0]);n[0]+=N.getX(i);n[1]+=N.getY(i);n[2]+=N.getZ(i)}}
    for(const n of G.values()){const l=Math.hypot(...n)||1;n[0]/=l;n[1]/=l;n[2]/=l}
    for(const p of h.parts){if(lv(p.k)<=pass||p.k=='opacity'&&p.g.index.count>9e3)continue;/* flokët e dendur s'kanë nevojë */sub(p.g,(P,i)=>p.k=='opacity'?null:G.get(key(P,i)))}
  }
}
function sub(g,nOf){
  const A=g.attributes,n=A.position.count,I=g.index.array,P=A.position.array,E=new Map(),ea=[],eb=[],out=new (n+I.length>65535?Uint32Array:Uint16Array)(I.length*4);
  const mid=(a,b)=>{const k=a<b?a*65536+b:b*65536+a;let m=E.get(k);if(m===undefined){m=n+ea.length;ea.push(a);eb.push(b);E.set(k,m)}return m};
  for(let t=0,o=0;t<I.length;t+=3){const a=I[t],b=I[t+1],c=I[t+2],x=mid(a,b),y=mid(b,c),z=mid(c,a);for(const v of[a,x,z,x,b,y,z,y,c,x,y,z])out[o++]=v}
  const e=ea.length,N=n+e,ext=(at,k,Ty,f)=>{const s=at.array,r=new Ty(N*k);r.set(s);f(s,r);return r};
  const NP=ext(A.position,3,Float32Array,(s,r)=>{for(let i=0;i<e;i++){const a=ea[i],b=eb[i],na=nOf(P,a),nb=nOf(P,b),m=[0,1,2].map(c=>(s[a*3+c]+s[b*3+c])/2);if(na&&nb){let da=0,db=0;for(let c=0;c<3;c++){da+=(m[c]-s[a*3+c])*na[c];db+=(m[c]-s[b*3+c])*nb[c]}const al=.72*Math.max(0,Math.min(1,(na[0]*nb[0]+na[1]*nb[1]+na[2]*nb[2]-.2)/.4));for(let c=0;c<3;c++)m[c]-=al*(da*na[c]+db*nb[c])/2}r.set(m,(n+i)*3)}});
  const avg=(k,nrm)=>(s,r)=>{for(let i=0;i<e;i++){const o=(n+i)*k;let l=0;for(let c=0;c<k;c++){const v=(s[ea[i]*k+c]+s[eb[i]*k+c])/2;r[o+c]=v;l+=v*v}if(nrm){l=32767/(Math.sqrt(l)||1);for(let c=0;c<k;c++)r[o+c]=Math.max(-32767,Math.min(32767,r[o+c]*l))}}};
  const NN=ext(A.normal,3,Int16Array,avg(3,1)),NU=ext(A.uv,2,Float32Array,avg(2));
  const si=A.skinIndex.array,sw=A.skinWeight.array,SI=new Uint8Array(N*4),SW=new Uint8Array(N*4);SI.set(si);SW.set(sw);
  for(let i=0;i<e;i++){const B=[],W=[];for(const v of[ea[i],eb[i]])for(let c=0;c<4;c++){const w=sw[v*4+c];if(!w)continue;const b=si[v*4+c],q=B.indexOf(b);q<0?(B.push(b),W.push(w)):W[q]+=w}
    const o=W.map((w,j)=>j).sort((x,y)=>W[y]-W[x]).slice(0,4);let t=0;for(const j of o)t+=W[j];let r=255;o.forEach((j,c)=>{const w=c==o.length-1?r:Math.round(W[j]/t*255);SI[(n+i)*4+c]=B[j];SW[(n+i)*4+c]=Math.max(0,Math.min(r,w));r-=SW[(n+i)*4+c]})}
  g.setAttribute('position',new T.BufferAttribute(NP,3));g.setAttribute('normal',new T.BufferAttribute(NN,3,true));g.setAttribute('uv',new T.BufferAttribute(NU,2));g.setAttribute('skinIndex',new T.BufferAttribute(SI,4));g.setAttribute('skinWeight',new T.BufferAttribute(SW,4,true));g.setIndex(new T.BufferAttribute(out,1));
  if(g.morphAttributes.position)g.morphAttributes.position=g.morphAttributes.position.map(m=>new T.BufferAttribute(ext(m,3,Float32Array,avg(3)),3));
}
// Mishi: kanali i kuq përhapet më larg, si te lëkura e vërtetë. Infeksioni: zbehje, vena, kafshim, sy
const INF=`
uniform vec4 uInf;uniform float uTurn;uniform vec4 uBP;uniform sampler2D iA,iB,iN;varying vec3 vBP;float iW=0.;
#ifdef MK
uniform vec3 uBA,uBB;uniform vec4 uBK;
#else
const vec3 uBA=vec3(.085,.006,.005),uBB=vec3(.016,.0022,.002);const vec4 uBK=vec4(0.);
#endif
float h31(vec3 p){p=fract(p*.1031);p+=dot(p,p.zyx+31.32);return fract((p.x+p.y)*p.z);}
float vn(vec3 p){vec3 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(mix(h31(i),h31(i+vec3(1,0,0)),f.x),mix(h31(i+vec3(0,1,0)),h31(i+vec3(1,1,0)),f.x),f.y),mix(mix(h31(i+vec3(0,0,1)),h31(i+vec3(1,0,1)),f.x),mix(h31(i+vec3(0,1,1)),h31(i+vec3(1,1,1)),f.x),f.y),f.z);}
float fb(vec3 p){return vn(p)*.5+vn(p*2.1+7.)*.27+vn(p*4.3+3.)*.15+vn(p*9.1)*.08-.5;}
`;
export function skinShader(m,u){
  m.onBeforeCompile=s=>{
    Object.assign(s.uniforms,u);
    s.vertexShader=s.vertexShader.replace('#include <common>','#include <common>\n#ifdef INFECT\nvarying vec3 vBP;\n#endif').replace('#include <begin_vertex>','#include <begin_vertex>\n#ifdef MHEAD\n{vec2 q=(uv-vec2(.069,.8125))/vec2(.034,.045);float k=1.-smoothstep(.55,1.05,dot(q,q));transformed.yz-=vec2(.0045,.004)*k;}\n#endif\n#ifdef INFECT\nvBP=position;\n#endif');
    s.fragmentShader=s.fragmentShader.replace('#include <common>','#include <common>\nuniform float uSkin;uniform vec3 uTint,uCloth;float skM=0.,gM=1.;vec3 gN0;\n#ifdef INFECT'+INF+'#endif')
     .replace('#include <normal_fragment_maps>',`gN0=normal;
#include <normal_fragment_maps>
#if defined(INFECT)&&defined(IHEAD)&&defined(USE_NORMALMAP_TANGENTSPACE)
 {vec2 q=(texture2D(iN,vMapUv).xy*2.-1.)*vec2(1.,-1.);normal=normalize(normal+tbn*vec3(q*max(iW,.0),0.));}
#endif`)
     .replace('#include <color_fragment>',`#include <color_fragment>
#ifdef IEYE
 {vec3 ia=texture2D(iA,vMapUv).rgb;float e=max(uInf.w,uTurn);diffuseColor.rgb*=mix(vec3(1.),vec3(.86,.70,.55),min(1.,e*1.2)*(1.-ia.g));diffuseColor.rgb=mix(diffuseColor.rgb,vec3(.30,.012,.008),ia.r*min(.92,e*1.5));
 float k=ia.g*max(uTurn,smoothstep(.35,1.,uInf.w));diffuseColor.rgb=mix(diffuseColor.rgb,vec3(.44,.50,.47),k*.9);}
#endif`)
     .replace('#include <roughnessmap_fragment>',`float roughnessFactor=roughness;
#ifdef USE_ROUGHNESSMAP
 vec4 orm=texture2D(roughnessMap,vRoughnessMapUv);roughnessFactor*=orm.g;skM=orm.b*uSkin;diffuseColor.rgb*=mix(uCloth,uTint,skM);
#ifdef MHEAD
 // goja: gjuha rozë, dhëmbët pak të hijezuar, thellësia e errët; shkëlqimi hiqet te lights_physical (gM), se ai e bënte gjuhën të bardhë
 if(vMapUv.x<.21&&vMapUv.y>.596){vec2 q=(vMapUv-vec2(.069,.8125))/vec2(.034,.045);float tn=1.-smoothstep(.85,1.15,dot(q,q)),wh=smoothstep(.05,.22,diffuseColor.g)*(1.-tn);
  diffuseColor.rgb*=mix(mix(vec3(.42,.34,.33),vec3(.60,.55,.47),wh),vec3(3.3,2.0,1.8),tn);roughnessFactor=.6;gM=mix(.12,.45,wh);skM*=1.-wh;}
#endif
#endif
#ifdef INFECT
 {vec3 c=diffuseColor.rgb;float n=fb(vBP*16.),n2=fb(vBP*5.+9.),pal=clamp(uInf.x*.8+uTurn*.5,0.,1.),g=dot(c,vec3(.25,.62,.13));
 vec3 dd=mix(vec3(g),c,.38-.2*uTurn)*vec3(.80,.83,.66)*(1.+n*.3);dd*=mix(vec3(1.),vec3(.62,.40,.46),smoothstep(.02,.28,n2)*(.35+.35*uTurn));c=mix(c,dd,skM*pal);
 #ifdef IHEAD
 vec3 ia=texture2D(iA,vMapUv).rgb;vec4 ib=texture2D(iB,vMapUv);
 c*=1.-skM*ia.g*(.5*uInf.x+.45*uTurn)*vec3(.72,1.,.98);c*=mix(vec3(1.),vec3(.5,.36,.34),skM*ia.b*(.25*uInf.x+.6*uTurn));
 float v=min(1.,ia.r*(uInf.y*1.05+uTurn*.6));c*=mix(vec3(1.),vec3(.13,.12,.25),skM*v*.85);iW=skM*v*.5;
 float bz=step(1.-vMapUv.y,.485)*step(vMapUv.x,.47),al=max(0.,(ib.a-.035)/.965)*mix(uTurn,uInf.z*(1.-uBK.y),bz);al=smoothstep(.12,.6,al);c=mix(c,ib.rgb*(1.+n*.4),al*.96);roughnessFactor=mix(roughnessFactor,.27,al);skM*=1.-al;iW=max(iW,al);
 #endif
 if(uBP.w>0.){vec3 d=vBP-uBP.xyz;
  #ifdef KEMBE
  d.x=abs(vBP.x)-uBP.x;
  #endif
  d.y*=mix(d.y<0.?.5:1.7,1.,uBK.z);float l=length(d)/uBP.w,f=1.-l+(n*.75+fb(vBP*vec3(34.,4.,34.))*.5)*(1.-.88*uBK.z),a=smoothstep(0.,.14-.09*uBK.z,f)*smoothstep(0.,.2,uInf.z);c*=mix(vec3(1.),vec3(1.02,.50,.46),skM*uBK.x*smoothstep(2.3,.9,l+n)*.85);
  #ifdef IHEAD
  a*=smoothstep(1.50,1.44,vBP.y);
  #endif
  c=mix(c,mix(uBA,uBB,smoothstep(.1,.8,f+n*(1.-uBK.z)))*(1.+n*.5*(1.-.7*uBK.z)),a*.95);roughnessFactor=mix(roughnessFactor,.66+.24*uBK.z,a);skM*=1.-a;}
 #ifndef IHEAD
 {float f=uTurn*1.5-1.5+smoothstep(.42,.7,abs(vBP.x))*1.1+n*.9,a=smoothstep(0.,.2,f);c=mix(c,mix(vec3(.085,.006,.005),vec3(.016,.0022,.002),smoothstep(.1,.7,f)),a*.9);roughnessFactor=mix(roughnessFactor,.4,a);}
 #endif
 diffuseColor.rgb=c;}
#endif`)
     .replace('#include <lights_physical_fragment>','#include <lights_physical_fragment>\nmaterial.specularColor*=gM;material.specularF90*=gM;')
     .replace('#include <lights_physical_pars_fragment>',T.ShaderChunk.lights_physical_pars_fragment.replace('float dotNL = saturate( dot( geometryNormal, directLight.direction ) );','float dotNL=saturate(dot(geometryNormal,directLight.direction));vec3 nR=normalize(mix(geometryNormal,gN0,.75*skM)),nG=normalize(mix(geometryNormal,gN0,.35*skM));vec3 wr=vec3(.21,.09,.05)*skM;vec3 sN=clamp((vec3(dot(nR,directLight.direction),dot(nG,directLight.direction),dot(geometryNormal,directLight.direction))+wr)/(1.+wr),0.,1.);')
      .replace('reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );','reflectedLight.directDiffuse += sN*directLight.color * BRDF_Lambert( material.diffuseColor );'));
  };
}
export class Human{
  constructor(h,id,o={}){
    this.h=h;this.id=id;this.o=o;this.root=new T.Group();
    const M=h.bw.map(b=>new T.Matrix4().set(b[0],b[3],b[6],b[9]/100,b[1],b[4],b[7],b[10]/100,b[2],b[5],b[8],b[11]/100,0,0,0,1));
    this.bones=h.names.map(n=>{const b=new T.Bone();b.name=n;return b});this.b={};
    h.names.forEach((n,i)=>{const b=this.bones[i],p=h.par[i],L=p<0?M[i].clone():M[p].clone().invert().multiply(M[i]);L.decompose(b.position,b.quaternion,b.scale);b.userData.q0=b.quaternion.clone();b.userData.p0=b.position.clone();b.userData.w0=new T.Quaternion().setFromRotationMatrix(M[i]);p<0?this.root.add(b):this.bones[p].add(b);this.b[n]=b});
    this.sk=new T.Skeleton(this.bones,M.map(m=>m.clone().invert()));this.mesh={};this.mats=[];this.tx=[];this.mo=Object.fromEntries(h.mn.map((n,i)=>[n,i]));this.w=new Float32Array(h.mn.length);
    const d='t/'+id+'_';this.inf={uInf:{value:new T.Vector4(...(o.inf||[0,0,0,0]))},uTurn:{value:0},uBP:{value:new T.Vector4(...(o.bp||[0,0,0,0]))}};const nj=o.mk,kb=o.kembe||nj&&!o.inf;/* njolla pa infeksion: vetëm te trupi */if(nj){if(!o.inf)this.inf.uInf.value.z=1;Object.assign(this.inf,{uBA:{value:new T.Vector3(.085,.006,.005)},uBB:{value:new T.Vector3(.016,.0022,.002)},uBK:{value:new T.Vector4(0,1,0,0)}})}if(o.inf&&!kb)Object.assign(this.inf,{iA:{value:ctex('t/inf_a.webp')},iB:{value:ctex('t/inf_b.webp',true)},iN:{value:ctex('t/inf_n.webp')}});if(o.inf&&!kb)this.tx.push(this.inf.iA.value,this.inf.iB.value,this.inf.iN.value);
    for(const p of h.parts){
      const k=p.k,m=new T.MeshStandardMaterial({envMapIntensity:o.env??.6}),u={uSkin:{value:1},uTint:{value:new T.Color(o.tint||'#fff')},uCloth:{value:new T.Color(k=='body'&&o.cloth||'#fff')},...this.inf};m.defines={STANDARD:'',...(k=='head'?{MHEAD:''}:{}),...(nj&&(k=='body'||o.inf)?{MK:''}:{}),...(kb?k=='body'?{INFECT:'',...(o.kembe?{KEMBE:''}:{})}:{}:o.inf?{INFECT:'',...(k=='head'?{IHEAD:''}:k=='eye'?{IEYE:''}:{})}:{})};
      if(k=='eye'){m.map=ctex(d+'head.webp',true,4,o.v);m.roughness=.07;m.envMapIntensity=1.4;m.userData.eye=1;if(o.inf&&!kb)skinShader(m,u)}
      else if(k=='opacity'||k=='glasses'){m.map=ctex(d+k+'.webp',true,4,o.v);m.roughness=.62;m.side=T.DoubleSide;m.alphaTest=.5}
      else{m.map=ctex(d+k+'.webp',true,8,o.v);m.normalMap=ctex(d+k+'_n.webp',false,4,o.v);m.roughnessMap=ctex(d+k+'_r.webp',false,4,o.v);m.roughness=1;if(o.cut&&k=='head')m.alphaTest=.5;m.normalScale.set(1,-1);skinShader(m,u)}
      for(const q of['map','normalMap','roughnessMap'])if(m[q])this.tx.push(m[q]);m.userData.u=u;const x=new T.SkinnedMesh(p.g,m);x.frustumCulled=false;x.bind(this.sk,new T.Matrix4());x.castShadow=x.receiveShadow=true;if(p.m)x.morphTargetInfluences=Array(p.m.length).fill(0);
      this.root.add(x);this.mesh[k]=x;this.mats.push(m);
      if(k=='opacity'){const ud=m.userData;m.userData={};const m2=m.clone();m.userData=ud;m2.alphaTest=.02;m2.transparent=true;m2.depthWrite=false;const y=new T.SkinnedMesh(p.g,m2);y.frustumCulled=false;y.bind(this.sk,new T.Matrix4());y.receiveShadow=true;y.renderOrder=2;if(p.m)y.morphTargetInfluences=x.morphTargetInfluences;this.root.add(y);this.mats.push(m2);this.mesh.opacity2=y}
    }
  }
  morph(){for(const k in this.mesh){const i=this.mesh[k].morphTargetInfluences;if(i)for(let j=0;j<this.w.length;j++)i[j]=this.w[j]}}
  setEnv(e,i=1){for(const m of this.mats){m.envMap=e;m.envMapIntensity=i*(m.userData.eye?1.5:1)}}
  ready(){return Promise.all(this.tx.map(t=>t.ready))}
  dispose(){if(this.gone)return;this.gone=1;this.root.removeFromParent();this.tx.forEach(dropTex);this.mats.forEach(m=>m.dispose());for(const p of this.h.parts)p.g.dispose();this.sk.dispose()}
}
// Lëvizje të regjistruara nga njerëz të vërtetë
let AN=null;const ZR={z_idle:1,z_angry:1,z_run:1};
export async function loadAnims(){if(AN)return AN;const b=await getBin('m/an.txt'),hl=new DataView(b).getUint32(0,true),h=JSON.parse(new TextDecoder().decode(new Uint8Array(b,4,hl))),o=4+hl,m=h.b.length,f=h.f.length;AN={h,c:{}};
  for(const c of h.c){const a=o+c.o;AN.c[c.n]={n:c.k,fps:c.fps,v:c.v,g:c.g,q:new Int16Array(b.slice(a,a+c.k*m*8)),p:new Int16Array(b.slice(a+c.k*m*8,a+c.k*m*8+c.k*6)),f:new Int16Array(b.slice(a+c.k*m*8+c.k*6,a+c.k*m*8+c.k*6+c.g*f*8)),leg:ZR[c.n]?h.leg.zr:h.leg[c.n[0]],dur:c.k/c.fps}}return AN}
function nl(A,i,j,w,O,o){let x=A[i],y=A[i+1],z=A[i+2],q=A[i+3],a=A[j],b=A[j+1],c=A[j+2],d=A[j+3];if(x*a+y*b+z*c+q*d<0){a=-a;b=-b;c=-c;d=-d}x+=(a-x)*w;y+=(b-y)*w;z+=(c-z)*w;q+=(d-q)*w;const l=1/Math.sqrt(x*x+y*y+z*z+q*q);O[o]=x*l;O[o+1]=y*l;O[o+2]=z*l;O[o+3]=q*l}
export function sample(c,t,O){ // O: Float32Array((m+f)*4+3)
  const m=AN.h.b.length,f=AN.h.f.length,x=((t%c.dur)+c.dur)%c.dur*c.fps,i=Math.floor(x)%c.n,j=(i+1)%c.n,w=x-Math.floor(x);
  for(let k=0;k<m;k++)nl(c.q,(i*m+k)*4,(j*m+k)*4,w,O,k*4);const y=x/5,a=Math.floor(y)%c.g,b=(a+1)%c.g,v=y-Math.floor(y);for(let k=0;k<f;k++)nl(c.f,(a*f+k)*4,(b*f+k)*4,v,O,(m+k)*4);
  const e=(m+f)*4;for(let k=0;k<3;k++)O[e+k]=(c.p[i*3+k]+(c.p[j*3+k]-c.p[i*3+k])*w)/5000;return O}
const _q=new T.Quaternion(),_q2=new T.Quaternion(),_q3=new T.Quaternion(),_v=new T.Vector3(),_v2=new T.Vector3(),_v3=new T.Vector3(),_v4=new T.Vector3(),_m=new T.Matrix4(),X=new T.Vector3(1,0,0),Y=new T.Vector3(0,1,0),Z=new T.Vector3(0,0,1),cl=(x,a,b)=>x<a?a:x>b?b:x,rnd=(a,b)=>a+Math.random()*(b-a);
const VI={PP:0,FF:1,TH:2,DD:3,KK:4,CH:5,SS:6,nn:7,RR:8,aa:9,E:10,I:11,O:12,U:13};
// shkalla e ecjeve me hapa të barazuar (o: zhvendosja që këmba e majtë të bjerë në të njëjtin çast)
let SK=null,LG=[],LGS=new Set();
function shkalla(){if(SK)return SK;const all=AN.h.b.concat(AN.h.f);LG=all.map((n,i)=>/^Bip01$|Pelvis|Spine$|Thigh|Calf|Foot|Toe/.test(n)?i:-1).filter(i=>i>=0);LGS=new Set(LG);const ix=all.map((n,i)=>/Thigh|Calf/.test(n)?i:-1).filter(i=>i>=0),A=new Float32Array(all.length*4+3),K=24,get=(c,o)=>Array.from({length:K},(_,k)=>{sample(c,(k/K+o)*c.dur,A);return ix.flatMap(j=>[A[j*4],A[j*4+1],A[j*4+2],A[j*4+3]])});
  let ref=null;SK=['m_walk','m_fast','m_run','z_run'].map(n=>{const c=AN.c[n];let o=0;if(ref){let bd=1e9;const P=get(c,0);for(let s=0;s<K;s++){let d=0;for(let k=0;k<K;k++){const x=P[(k+s)%K],y=ref[k];for(let j=0;j<x.length;j+=4)d+=1-Math.abs(x[j]*y[j]+x[j+1]*y[j+1]+x[j+2]*y[j+2]+x[j+3]*y[j+3])}if(d<bd){bd=d;o=s/K}}}ref=get(c,o);return{c,o}});return SK}
// Aktori: lëvizje e përzier + frymëmarrje, vështrim, pulitje, buzë, dridhje, duar
export class Actor extends Human{
  constructor(h,id,o={}){
    super(h,id,o);const m=AN.h.b.length,f=AN.h.f.length;this.sx=o.z?'z':o.f?'f':'m';this.nb=AN.h.b.concat(AN.h.f).map(n=>this.b[n]);this.A=new Float32Array((m+f)*4+3);this.B=new Float32Array((m+f)*4+3);this.cl=null;this.ol=null;this.t=rnd(0,9);this.at=0;this.ot=0;this.fd=1;this.fs=0;this.rate=1;
    this.leg=this.b.L_Calf.position.length()+this.b.L_Foot.position.length();this.blinkT=rnd(1,3);this.bl=0;this.yaw=0;this.pit=0;this.eyeY=0;this.eyeP=0;this.sacT=0;this.sx0=0;this.sy0=0;this.look=null;this.lookW=1;this.face={};this.fc={};this.vis=new Float32Array(14);this.sp=null;this.tw=0;this.twT=rnd(1,4);this.br=rnd(0,6);this.breath=o.breath??1;this.blinks=o.blinks??1;this.twitch=o.twitch||0;this.ta=this.tb=0;this.reach=[0,0];this.rt=[new T.Vector3(),new T.Vector3()];this.jr=0;
  }
  clip(n){return AN.c[n]||AN.c[this.sx+'_'+n]||AN.c['m_'+n]}
  // kalimi te lëvizja tjetër; nëse ndërpritet një kalim i mëparshëm, niset nga poza e çastit, pa kërcim
  nis(){if(this.os=this.fd<1&&this.ua?1:0)(this.sn??=new Float32Array(this.A.length)).set(this.A);this.ol=this.cl;this.ot=this.at;this.or=this.rr}
  play(n,fade=.3,rate=1,at){const c=this.clip(n);if(this.gt){const G=this.gt,z=G.L[G.L.length-1];if(G.v>2.4){this.cl=z.c;this.at=(G.ph+z.o)*z.c.dur;this.rr=1}this.gt=null}this.rate=rate;if(c===this.cl)return c;this.nis();this.cl=c;this.rr=rate;this.at=at??rnd(0,c.dur);this.fd=this.ol?0:1;this.fs=fade?1/fade:99;return c}
  // nxitim pa prerje: nga ecja e rëndë te vrapi, hapat ndjekin shpejtësinë v (m/s) që këmbët të mos rrëshqasin
  gait(v){if(!this.gt){const z=this.clip('z_walk');if(this.cl){this.nis();this.fd=0;this.fs=1/.55}this.cl=z;this.at=8.68;this.rate=this.rr=0;this.gt={v,ph:0,g:0,S:1,L:shkalla(),C:new Float32Array(this.A.length),D:new Float32Array(this.A.length)}}this.gt.v=v;return this.gt}
  gaitPose(dt,O){const G=this.gt,{L,C,D}=G,n=this.nb,m=n.length*4,sc=this.root.scale.x*this.leg*100/79.57,v=G.v,vz=this.cl.v*sc;this.at+=dt*Math.min(2.1,v/vz);sample(this.cl,this.at,O);
    let i=0;while(i<L.length-2&&v>L[i+1].c.v*sc)i++;const a=L[i],b=L[i+1],w=cl((v/sc-a.c.v)/(b.c.v-a.c.v),0,1),sa=a.c.v*a.c.dur,sb=b.c.v*b.c.dur,S=(sa+(sb-sa)*w)*sc;
    if(v>vz*2.1&&!G.on){G.on=1;let bd=1e9;for(let k=0;k<32;k++){sample(a.c,(k/32+a.o)*a.c.dur,C);let d=0;for(const j of LG)d+=1-Math.abs(O[j*4]*C[j*4]+O[j*4+1]*C[j*4+1]+O[j*4+2]*C[j*4+2]+O[j*4+3]*C[j*4+3]);if(d<bd){bd=d;G.ph=k/32}}}
    G.S=G.on?S:vz*1.5;if(!G.on)return;G.ph+=dt*v/S;G.g=Math.min(1,G.g+dt*6);const g=G.g*G.g*(3-2*G.g),z=L[L.length-1],u=cl((v/sc-1.1)/2.3,0,1)*g;
    sample(a.c,(G.ph+a.o)*a.c.dur,C);sample(b.c,(G.ph+b.o)*b.c.dur,D);for(const j of LG){nl2(C,D,j*4,w);nl2(O,C,j*4,g)}for(let k=m;k<O.length;k++)O[k]+=(C[k]+(D[k]-C[k])*w-O[k])*g;
    if(u>0){if(b!==z)sample(z.c,(G.ph+z.o)*z.c.dur,D);for(let j=0;j<n.length;j++)if(!LGS.has(j))nl2(O,D,j*4,u*u*(3-2*u))}}
  say(line,t0){this.sp=line?{l:line,t:-(t0||0)}:null}
  rotW(b,ax,a,w=1){ // rrotullim në hapësirën e personit
    b.parent.getWorldQuaternion(_q);this.root.getWorldQuaternion(_q2);_v.copy(ax).applyQuaternion(_q2).applyQuaternion(_q.invert());b.quaternion.premultiply(_q3.setFromAxisAngle(_v,a*w));b.updateMatrixWorld(true)}
  update(dt,cam){
    this.ec?.para(dt);const n=this.nb,O=this.A,P=this.B;this.t+=dt;this.at+=dt*this.rate;this.br+=dt*(this.pant?5.2:1.55);if(!this.cl)this.play('idle');if(this.gt)this.gaitPose(dt,O);else sample(this.cl,this.at,O);
    if(this.fd<1&&this.ol){this.fd=Math.min(1,this.fd+dt*this.fs);this.ot+=dt*(this.or||1);if(this.os)P.set(this.sn);else sample(this.ol,this.ot,P);const w=1-this.fd*this.fd*(3-2*this.fd);for(let i=0;i<n.length;i++)nl2(O,P,i*4,w);for(let i=n.length*4;i<O.length;i++)O[i]+=(P[i]-O[i])*w}
    this.ua=1;for(let i=0;i<n.length;i++)n[i].quaternion.set(O[i*4],O[i*4+1],O[i*4+2],O[i*4+3]);
    const e=n.length*4,k=this.leg*100/(this.cl.leg||82),r=this.b.Bip01;r.position.set(O[e]*k,O[e+1]*k,O[e+2]*k);this.root.updateMatrixWorld(true);
    const B=this.b,bs=Math.sin(this.br)*this.breath;this.rotW(B.Spine1,X,-bs*.012*(this.pant?2.4:1));this.rotW(B.Spine2,X,-bs*.014*(this.pant?2.4:1));if(this.lean)this.rotW(B.Spine1,X,this.lean);this.ec?.trup(dt);this.tors?.(dt); // ec: hapat dhe pesha e trupit (hapat.js); tors: kthimi i gjoksit kur dikush flet (cifti.js)
    // dridhje e të infektuarve
    if(this.twitch){this.twT-=dt;if(this.twT<0){this.twT=rnd(.5,3.4)/this.twitch;this.tw=1;this.ta=rnd(-1,1);this.tb=rnd(-.5,1)}this.tw*=Math.exp(-dt*7);const q=this.tw*Math.sin(this.t*46)*.5+this.tw*.7;this.rotW(B.Neck,Z,q*.26*this.ta);this.rotW(B.Head,Y,q*.2*this.tb);this.rotW(B.R_Clavicle,Z,q*.12)}
    if(this.tilt)this.rotW(B.Head,Z,this.tilt);
    // vështrimi
    const tg=this.eyeOn||this.look||cam;let ty=0,tp=0;if(tg&&this.lookW){B.Head.getWorldPosition(_v2);this.root.getWorldQuaternion(_q2);_v3.copy(tg).sub(_v2).applyQuaternion(_q2.invert());ty=Math.atan2(_v3.x,_v3.z);tp=Math.atan2(_v3.y-.09,Math.hypot(_v3.x,_v3.z));if(Math.abs(ty)>1.9)ty=0;
      // drejtimi i kokës nga klipi
      B.Head.getWorldQuaternion(_q);_v.set(0,0,1).applyQuaternion(_q3.copy(this.b.Head.userData.w0).invert()).applyQuaternion(_q).applyQuaternion(_q2);const hy=Math.atan2(_v.x,_v.z),hp=Math.asin(cl(_v.y,-1,1));this.hy=hy;this.hp=hp;
      const dy=cl(ty-hy,-1.05,1.05)*this.lookW,dp=cl(tp-hp,-(this.pm||.6),this.pm||.6)*this.lookW,s=1-Math.exp(-dt*(this.lookS||5));this.yaw+=(dy*.82-this.yaw)*s;this.pit+=(dp*.7-this.pit)*s;}
    else{const s=1-Math.exp(-dt*4);this.yaw-=this.yaw*s;this.pit-=this.pit*s}
    this.rotW(B.Neck,Y,this.yaw*.4);this.rotW(B.Neck,X,-this.pit*.4);this.rotW(B.Head,Y,this.yaw*.6);this.rotW(B.Head,X,-this.pit*.6);
    this.sacT-=dt;if(this.sacT<0){this.sacT=rnd(.5,2.2);const a=this.dead?.0:.05;this.sx0=rnd(-a,a);this.sy0=rnd(-a*.6,a*.6);if(Math.random()<.18&&!this.dead){this.sx0*=4;this.sacT=.45}}
    {const ey=cl((tg?ty-(this.hy||0)-this.yaw:0)+this.sx0,-.42,.42),ep=cl((tg?tp-(this.hp||0)-this.pit:0)+this.sy0,-.26,.26),s=1-Math.exp(-dt*28);this.eyeY+=(ey-this.eyeY)*s;this.eyeP+=(ep-this.eyeP)*s;for(const k of['LEye','REye']){const b=B[k];b.quaternion.copy(b.userData.q0);this.rotE(b,this.eyeY,-this.eyeP)}}
    // krahët pak larg trupit (xhaketë e gjerë, çantë anash); dora që mban diçka nuk preket
    if(this.larg)for(let i=0;i<2;i++){const w=1-Math.min(1,this.reach[i]);if(w>0)this.rotW(B[(i?'R_':'L_')+'UpperArm'],Z,i?-this.larg:this.larg,w)}
    // duart drejt një pike
    for(let i=0;i<2;i++)if(this.reach[i]>.01)this.ik(i,this.rt[i],this.reach[i]);
    if(this.muri!=null)this.prit();
    // pulitja
    this.blinkT-=dt;if(this.blinkT<0&&this.blinks>0){this.blinkT=rnd(1.6,5)/this.blinks;if(Math.random()<.15)this.blinkT=.28;this.bl=.0001}if(this.bl>0){this.bl+=dt/.17;if(this.bl>=1)this.bl=0}
    this.mouth(dt);this.morph();
  }
  // dera e mbyllur: as gishtat, as koka e atij jashtë nuk kalojnë përmes saj
  prit(){const B=this.b,z=n=>B[n]?B[n].getWorldPosition(_v2).z:-9,sc=this.root.scale.x,o=z('Head')+.14*sc-this.muri;if(o>0){this.root.position.z-=o;this.root.updateMatrixWorld(true)}
    for(let i=0;i<2;i++){const s=i?'R_':'L_';for(let q=0;q<4;q++){let m=Math.max(z(s+'Forearm')+.045*sc,z(s+'Hand')+.035*sc);for(let f=0;f<5;f++){const a=z(s+'Finger'+f+'1'),b=z(s+'Finger'+f+'2');m=Math.max(m,a+.014*sc,b+.014*sc,b+(b-a)*1.05+.010*sc)}const d=m-this.muri;if(d<=.001)break;B[s+'Hand'].getWorldPosition(_v4);_v4.z-=d+.002;this.ik(i,_v4,1)}}}
  rotE(b,y,p){b.parent.getWorldQuaternion(_q);this.root.getWorldQuaternion(_q2);_q.invert();B0.set(0,1,0).applyQuaternion(_q2).applyQuaternion(_q);
    // boshtet e kokës, jo të trupit
    this.b.Head.getWorldQuaternion(_q3);_q3.multiply(_q2.copy(this.b.Head.userData.w0).invert());const a=_v.set(0,1,0).applyQuaternion(_q3).applyQuaternion(_q),c=_v2.set(1,0,0).applyQuaternion(_q3).applyQuaternion(_q);b.quaternion.premultiply(_q2.setFromAxisAngle(a,y)).premultiply(_q2.setFromAxisAngle(c,p))}
  mouth(dt){
    const w=this.w,V=this.vis,mo=this.mo;let L=null,am=1;V0.fill(0);
    if(this.sp){this.sp.t=this.sp.l.now?this.sp.l.now():this.sp.t+dt;const s=this.sp,v=s.l.v,t=s.t+.03,m=s.l.a?.045:.07;L=s.l.a;if(L)am=.5+.075*(+L[Math.max(0,t*25|0)]||0);if(t>s.l.d+.15)this.sp=null;else for(let i=0;i<v.length;i+=3){const a=v[i],b=v[i+1],k=v[i+2];if(k<0||t<a-m||t>b+m)continue;const x=Math.min(1,(t-a+m)/(m+.02))*Math.min(1,(b+m-t)/(m+.02));V0[k]=Math.max(V0[k],Math.max(0,x))}}
    // p, b, m e mbyllin gojën krejt
    const cz=1-.85*V0[0];for(let i=1;i<14;i++)V0[i]*=cz*(i>8?am:1);
    const s=1-Math.exp(-dt*(L?42:30)),gn=L?.8:this.dead?.55:.64;let j=0;for(let i=0;i<14;i++){V[i]+=(V0[i]-V[i])*s;w[i]=V[i]*gn;j=Math.max(j,V[i]*[0,.12,.2,.2,.3,.2,.12,.2,.25,1,.62,.38,.72,.3][i])}
    if(this.gju)w[4]=Math.max(w[4],this.gju*w[9]);/* kur bërtet: gjuha mbetet brenda, shihet hapësira nën dhëmbë */
    const F=this.fc,T_=this.face,g=1-Math.exp(-dt*(this.fcS||5));for(const k of FK)F[k]=(F[k]||0)+((T_[k]||0)-(F[k]||0))*g;
    for(const k of FK)w[mo[k]]=F[k];w[mo.blink]=Math.max(F.blink||0,this.bl>0?Math.sin(this.bl*Math.PI)*1.05:0);w[mo.jaw]=Math.min(1,(F.jaw||0)+j*.05);
    const jb=this.b.MJaw;jb.quaternion.copy(jb.userData.q0);const op=(F.jaw||0)*.36+j*.045;if(op>.002||this.jr){this.b.Head.getWorldQuaternion(_q3);_q3.multiply(_q2.copy(this.b.Head.userData.w0).invert());jb.parent.getWorldQuaternion(_q).invert();_v.set(1,0,0).applyQuaternion(_q3).applyQuaternion(_q);jb.quaternion.premultiply(_q2.setFromAxisAngle(_v,op));if(this.jr){_v.set(0,0,1).applyQuaternion(_q3).applyQuaternion(_q);jb.quaternion.premultiply(_q2.setFromAxisAngle(_v,this.jr*op))}}
  }
  ik(i,tgt,w){ // krah me dy kocka
    const s=i?'R_':'L_',U=this.b[s+'UpperArm'],F=this.b[s+'Forearm'],H=this.b[s+'Hand'];const a=U.getWorldPosition(IA),b=F.getWorldPosition(IB),c=H.getWorldPosition(IC);const l1=a.distanceTo(b),l2=b.distanceTo(c);ID.copy(c).lerp(tgt,w).sub(a);const d=cl(ID.length(),.12,(l1+l2)*.985),dir=ID.normalize();
    // boshti i bërrylit: poshtë dhe jashtë
    this.root.getWorldQuaternion(_q3);IE.set(i?-.55:.55,-.8,-.25).applyQuaternion(_q3);IE.addScaledVector(dir,-IE.dot(dir)).normalize();const ca=cl((l1*l1+d*d-l2*l2)/(2*l1*d),-1,1),sa=Math.sqrt(1-ca*ca);const el=_v3.copy(a).addScaledVector(dir,l1*ca).addScaledVector(IE,l1*sa);
    aim(U,b.sub(a),_v.copy(el).sub(a));U.updateMatrixWorld(true);F.getWorldPosition(IB);H.getWorldPosition(IC);aim(F,IC.sub(IB),_v.copy(a).addScaledVector(dir,d).sub(IB));F.updateMatrixWorld(true);
  }
}
const V0=new Float32Array(14),B0=new T.Vector3(),IA=new T.Vector3(),IB=new T.Vector3(),IC=new T.Vector3(),ID=new T.Vector3(),IE=new T.Vector3(),FK=['jaw','browUp','browDown','wide','squint','frown','stretch','smile','upUp','lowDown','sneer','blink'];
function aim(b,from,to){_q.setFromUnitVectors(from.normalize(),to.normalize());b.parent.getWorldQuaternion(_q2);_q3.copy(_q2).invert().multiply(_q).multiply(_q2);b.quaternion.premultiply(_q3)}
function nl2(O,P,o,w){let x=O[o],y=O[o+1],z=O[o+2],q=O[o+3],a=P[o],b=P[o+1],c=P[o+2],d=P[o+3];if(x*a+y*b+z*c+q*d<0){a=-a;b=-b;c=-c;d=-d}x+=(a-x)*w;y+=(b-y)*w;z+=(c-z)*w;q+=(d-q)*w;const l=1/Math.sqrt(x*x+y*y+z*z+q*q);O[o]=x*l;O[o+1]=y*l;O[o+2]=z*l;O[o+3]=q*l}
export {VI};
