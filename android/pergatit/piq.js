// Pjek nga faqja e lojës çka aplikacioni nuk e llogarit vetë: gjeometrinë e liftit dhe të korridoreve,
// pasqyrimet e ambientit dhe fotot që faqja i vizaton vetë.   node piq.js <dosja loja> <dalja>
const {chromium}=require('playwright'),http=require('http'),fs=require('fs'),path=require('path');
const [,,LOJA,DALJA]=process.argv,LL={'.js':'text/javascript','.json':'application/json','.html':'text/html','.webp':'image/webp','.mp3':'audio/mpeg','.txt':'text/plain'};
const S=http.createServer((q,r)=>{const f=path.join(LOJA,decodeURIComponent(q.url.split('?')[0]).replace(/\/$/,'/index.html'));if(!f.startsWith(LOJA)||!fs.existsSync(f)){r.writeHead(404);r.end();return}r.writeHead(200,{'content-type':LL[path.extname(f)]||'application/octet-stream'});fs.createReadStream(f).pipe(r)});
const ruaj=(n,b)=>{const f=path.join(DALJA,n);fs.mkdirSync(path.dirname(f),{recursive:true});fs.writeFileSync(f,b);console.log(n,b.length)};
S.listen(0,'127.0.0.1',async()=>{
 const b=await chromium.launch({args:['--enable-unsafe-swiftshader','--use-gl=swiftshader','--ignore-gpu-blocklist']});
 try{const p=await b.newPage({viewport:{width:320,height:400}});p.setDefaultTimeout(120000);p.on('pageerror',x=>console.error(x.message));
  // rastësia e njëjtë çdo herë, që fotot e pjekura të mos ndryshojnë kot
  await p.addInitScript(()=>{window.__noraf=1;window.__fast=1;window.LOW=false;let s=20250;Math.random=()=>{s=(s*1103515245+12345)%2147483648;return s/2147483648}});
  await p.goto(`http://127.0.0.1:${S.address().port}/`);await p.waitForSelector('#go:not([hidden])',{state:'attached'});
  // ---- gjeometria
  for(const k of['cab','banesa','spital','zyra','bodrum']){const r=await p.evaluate(async k=>{const {cabin,corridor}=await import(new URL('geo.js',location.href).href),g=k=='cab'?cabin():corridor(k),G=g.geoms(),H={m:[],f:k=='cab'?[]:g.m.floor.l.slice(0,8),lamps:g.lamps},P=[];let o=0;const shto=a=>{const u=new Uint8Array(a.buffer,a.byteOffset,a.byteLength);P.push(u);o+=u.length};
     for(const n in G){if(n=='portal')continue;const a=G[n].attributes;H.m.push({k:n,n:a.position.count,ni:G[n].index.count,o});shto(new Float32Array(a.position.array));shto(new Float32Array(a.normal.array));shto(new Float32Array(a.uv.array));shto(new Float32Array(a.uv1.array));shto(new Uint32Array(G[n].index.array))}
     let h=JSON.stringify(H);while((h.length+4)%4)h+=' ';const u=new Uint8Array(4+h.length+o);new DataView(u.buffer).setUint32(0,h.length,true);u.set(new TextEncoder().encode(h),4);let q=4+h.length;for(const x of P){u.set(x,q);q+=x.length}let s='';for(let i=0;i<u.length;i+=32768)s+=String.fromCharCode(...u.subarray(i,i+32768));return btoa(s)},k);ruaj('g/'+k+'.bin',Buffer.from(r,'base64'))}
  // ---- fotot e vizatuara në faqe
  const F=await p.evaluate(async()=>{const W=__g.W,R={},m=async(n,c,q=.92)=>{R[n]=c.toDataURL('image/webp',q)};for(const k of['banesa','spital','zyra','bodrum'])await W.theme(k);const gj=(k,n)=>W.cache[k].M.find(x=>x.name==n).material.map.image;
    m('meter',gj('banesa','meter'));m('night',gj('banesa','night'));m('fire',gj('spital','meter'));m('cab',gj('zyra','cabi'));m('board',gj('zyra','board'));m('sheet',gj('zyra','sheet'));m('elec',gj('bodrum','meter2'));
    m('exit',[...W.cabM,...Object.values(W.cache).flatMap(q=>q.M)].find(x=>x.material.userData.e=='exit').material.map.image);m('cookie',W.torch.map.image,1);
    W.pusi();let pu=null;W.pus.traverse(o=>{if(o.material?.map&&!pu)pu=o.material.map.image});m('pusi',pu);W.dalja(1);let ag=null;W.dl.traverse(o=>{if(o.material?.map&&!ag)ag=o.material.map.image});m('agimi',ag);W.dalja(0);W.ndalu();return R});
  for(const n in F)ruaj('b/'+n+'.webp',Buffer.from(F[n].split(',')[1],'base64'));
  // ---- teksturat që faqja i vizaton për njerëzit: shamia, këmisha, thurja, pëlhura, lecka
  const N=await p.evaluate(async()=>{const R={},imp=n=>import(new URL(n,location.href).href),{strategi,printTex}=await imp('strategi.js'),{kapela}=await imp('cifti.js'),{jehona}=await imp('jehona.js'),q=(n,c,k)=>R[n]=c.toDataURL('image/webp',k),cv=p=>{const S=new Set();p.root.traverse(o=>{for(const t of[o.material?.map,o.material?.bumpMap])if(t?.image instanceof HTMLCanvasElement)S.add(t.image)});return[...S]};
    q('print',printTex().image,.92);q('shami',cv(strategi(await __g.make('arberi',{})))[0],.92);q('thurje',cv(kapela(await __g.make('plaku',{}),{}))[0],1);q('pelhure',cv(kapela(await __g.make('puntori',{}),{strehe:1}))[0],1);q('lecka',cv(jehona(await __g.make('z4',{z:1,f:1})))[0],.92);return R});
  for(const n in N)ruaj('t/'+n+'.webp',Buffer.from(N[n].split(',')[1],'base64'));
  // ---- pasqyrimet: shtatë nivele, secili me vrazhdësinë e vet, në RGB9E5
  for(const k of['cab','banesa','spital','zyra','bodrum']){const r=await p.evaluate(async k=>{const T=await import('three'),W=__g.W,r=W.r;if(k!='cab')await W.theme(k);const t=k=='cab'?W.env0:W.s.environment,N=[.0525,.09,.15,.28,.5,.8,1.0],H=t.image.height,mx=Math.log2(H)-2,B=[];
     const M=new T.ShaderMaterial({defines:{ENVMAP_TYPE_CUBE_UV:'',CUBEUV_TEXEL_WIDTH:(1/(3*Math.max(2**mx,7*16))).toFixed(10),CUBEUV_TEXEL_HEIGHT:(1/H).toFixed(10),CUBEUV_MAX_MIP:mx+'.0'},uniforms:{e:{value:t},f:{value:0},r:{value:0}},vertexShader:'varying vec2 u;void main(){u=uv*2.-1.;gl_Position=vec4(position.xy,0.,1.);}',
       fragmentShader:`varying vec2 u;uniform sampler2D e;uniform int f;uniform float r;\n${T.ShaderChunk.cube_uv_reflection_fragment}\nvoid main(){float s=u.x,t=u.y;vec3 d=f==0?vec3(1.,-t,-s):f==1?vec3(-1.,-t,s):f==2?vec3(s,1.,t):f==3?vec3(s,-1.,-t):f==4?vec3(s,-t,1.):vec3(-s,-t,-1.);gl_FragColor=vec4(textureCubeUV(e,normalize(d),r).rgb,1.);}`,depthTest:false,depthWrite:false});
     const s=new T.Scene(),c=new T.Camera(),q=new T.Mesh(new T.PlaneGeometry(2,2),M);q.frustumCulled=false;s.add(q);const L=k=='zyra'?0:1;
     for(let l=L;l<7;l++){const n=256>>l,rt=new T.WebGLRenderTarget(n,n,{type:T.FloatType,minFilter:T.NearestFilter,magFilter:T.NearestFilter,depthBuffer:false});for(let f=0;f<6;f++){M.uniforms.f.value=f;M.uniforms.r.value=N[l];r.setRenderTarget(rt);r.render(s,c);const a=new Float32Array(n*n*4);r.readRenderTargetPixels(rt,0,0,n,n,a);
        // piksela: rreshti 0 është poshtë (t=-1), pikërisht siç e pret GL-ja për faqen e kubit
        const o=new Uint32Array(n*n);for(let i=0;i<n*n;i++){const x=v=>Math.min(65408,Math.max(0,v)),R=x(a[i*4]),G=x(a[i*4+1]),Bl=x(a[i*4+2]),m=Math.max(R,G,Bl);let e=Math.max(-16,Math.floor(Math.log2(m||1e-9)))+16;let d=2**(e-24);if(Math.floor(m/d+.5)==512){d*=2;e++}o[i]=(Math.floor(R/d+.5)|Math.floor(G/d+.5)<<9|Math.floor(Bl/d+.5)<<18|e<<27)>>>0}B.push(new Uint8Array(o.buffer))}rt.dispose()}r.setRenderTarget(null);
     const n=B.reduce((a,x)=>a+x.length,0),u=new Uint8Array(4+n);new DataView(u.buffer).setUint32(0,256>>L,true);let i=4;for(const x of B){u.set(x,i);i+=x.length}let z='';for(let i=0;i<u.length;i+=32768)z+=String.fromCharCode(...u.subarray(i,i+32768));return[btoa(z),t.image.width,H,mx]},k);ruaj('b/'+k+'.env',Buffer.from(r[0],'base64'));console.log('  ambienti',k,r.slice(1).join(' '))}
 }finally{await b.close();S.close()}
});
