// Gjeometria e liftit dhe e korridoreve; e njëjta përdoret edhe për pjekjen e dritës
import * as T from 'three';
const V=(x,y,z)=>new T.Vector3(x,y,z);
export class Geo{
  constructor(n){this.n=n;this.m={};this.ch=[];this.em=[];this.lamps=[]}
  B(m){return this.m[m]||(this.m[m]={p:[],n:[],u:[],l:[],i:[]})}
  // katërkëndësh: kënd, dy brinjë; s = madhësia e pllakës në metra, fit = 0..1
  quad(m,p,a,b,o={}){
    const B=this.B(m),k=B.p.length/3,N=a.clone().cross(b).normalize(),w=a.length(),h=b.length(),s=o.s||1,u0=o.u||0,v0=o.v||0,U=o.fit?[o.f0||0,(o.f0||0)+(o.f1||1),0,1]:[u0,u0+w/s,v0,v0+h/s];
    for(const[x,y]of[[0,0],[1,0],[1,1],[0,1]]){B.p.push(p.x+a.x*x+b.x*y,p.y+a.y*x+b.y*y,p.z+a.z*x+b.z*y);B.n.push(N.x,N.y,N.z);let q=U[x],r=U[2+y];if(o.rot)[q,r]=[U[2+y]*(o.fit?1:1),U[x]];B.u.push(q,r);B.l.push(0,0)}
    B.i.push(k,k+1,k+2,k,k+2,k+3);if(!o.nolm)this.ch.push({B,k,w:w*(o.d||1),h:h*(o.d||1),n:1});if(o.em)this.em.push([m,k,o.em]);return this}
  box(m,x0,x1,y0,y1,z0,z1,o={}){const f=o.f||'xXyYzZ',X=x1-x0,Y=y1-y0,Z=z1-z0;
    if(f.includes('Z'))this.quad(m,V(x0,y0,z1),V(X,0,0),V(0,Y,0),o);if(f.includes('z'))this.quad(m,V(x1,y0,z0),V(-X,0,0),V(0,Y,0),o);if(f.includes('X'))this.quad(m,V(x1,y0,z1),V(0,0,-Z),V(0,Y,0),o);if(f.includes('x'))this.quad(m,V(x0,y0,z0),V(0,0,Z),V(0,Y,0),o);if(f.includes('Y'))this.quad(m,V(x0,y1,z1),V(X,0,0),V(0,0,-Z),o);if(f.includes('y'))this.quad(m,V(x0,y0,z0),V(X,0,0),V(0,0,Z),o);return this}
  // tub: nga a te b
  tube(m,a,b,r,n=10,o={}){const d=b.clone().sub(a),L=d.length(),D=d.clone().normalize(),x=Math.abs(D.y)>.9?V(1,0,0):V(0,1,0),e=x.cross(D).normalize(),f=D.clone().cross(e),B=this.B(m),k=B.p.length/3,s=o.s||.5;
    for(let i=0;i<=n;i++){const t=i/n*Math.PI*2,N=e.clone().multiplyScalar(Math.cos(t)).addScaledVector(f,Math.sin(t));for(const q of[0,1]){const P=a.clone().addScaledVector(N,r).addScaledVector(d,q);B.p.push(P.x,P.y,P.z);B.n.push(N.x,N.y,N.z);B.u.push(i/n*Math.PI*2*r/s,q*L/s);B.l.push(0,0)}if(i<n){const j=k+i*2;B.i.push(j,j+2,j+3,j,j+3,j+1)}}
    this.ch.push({B,k,w:Math.PI*2*r*(o.d||1),h:L*(o.d||1),n:n,tube:1});if(o.cap)for(const[P,S]of[[a,-1],[b,1]]){const c=B.p.length/3,N=D.clone().multiplyScalar(S);for(let i=0;i<n;i++){const t=i/n*Math.PI*2,Q=e.clone().multiplyScalar(Math.cos(t)*r).addScaledVector(f,Math.sin(t)*r).add(P);B.p.push(Q.x,Q.y,Q.z);B.n.push(N.x,N.y,N.z);B.u.push(.5+Math.cos(t)*r/s,.5+Math.sin(t)*r/s);B.l.push(0,0);if(i>1)S>0?B.i.push(c,c+i-1,c+i):B.i.push(c,c+i,c+i-1)}this.ch.push({B,k:c,w:2*r,h:2*r,n,cap:1,r})}return this}
  pack(size){ // vendos çdo sipërfaqe në hartën e dritës
    let area=0;for(const c of this.ch)area+=(c.w+.02)*(c.h+.02);let D=Math.sqrt(size*size*.86/area);const pad=2;
    for(;;){const L=this.ch.map(c=>({c,w:Math.max(2,Math.ceil(c.w*D)),h:Math.max(2,Math.ceil(c.h*D))}));for(const q of L)if(q.h>q.w){[q.w,q.h]=[q.h,q.w];q.r=1}L.sort((a,b)=>b.h-a.h||b.w-a.w);let x=1,y=1,sh=0,ok=1;for(const q of L){if(q.w+pad>size){ok=0;break}if(x+q.w+pad>size){x=1;y+=sh+pad;sh=0}q.x=x;q.y=y;x+=q.w+pad;sh=Math.max(sh,q.h);if(y+q.h+pad>size){ok=0;break}}
      if(ok){this.dens=D;for(const{c,x,y,w,h,r}of L){const S=(k,a,b)=>{if(r)[a,b]=[b,a];c.B.l[k*2]=(x+.5+a*(w-1))/size;c.B.l[k*2+1]=(y+.5+b*(h-1))/size};if(c.tube)for(let i=0;i<=c.n;i++){S(c.k+i*2,i/c.n,0);S(c.k+i*2+1,i/c.n,1)}else if(c.cap)for(let i=0;i<c.n;i++){const t=i/c.n*Math.PI*2;S(c.k+i,.5+Math.cos(t)/2,.5+Math.sin(t)/2)}else{S(c.k,0,0);S(c.k+1,1,0);S(c.k+2,1,1);S(c.k+3,0,1)}}return this}D*=.965}}
  geoms(){const R={};for(const k in this.m){const B=this.m[k],g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(B.p,3));g.setAttribute('normal',new T.Float32BufferAttribute(B.n,3));g.setAttribute('uv',new T.Float32BufferAttribute(B.u,2));g.setAttribute('uv1',new T.Float32BufferAttribute(B.l,2));g.setIndex(B.i);R[k]=g}return R}
}
export const DW=.62,DH=2.12,CW=.98,CD=1.95,CH=2.4,ZF=.0; // dera, kabina
export const LM={cab:512,kor:1024};
// ---------- kabina
export function cabin(){
  const g=new Geo('cab');
  g.quad('floor',V(-CW,0,CD),V(2*CW,0,0),V(0,0,-CD-.06),{s:.62});
  // mure prej panelesh çeliku
  const P=(m,p,a,b,o)=>g.quad(m,p,a,b,o);
  for(const s of[-1,1])for(let i=0;i<3;i++){const z0=CD-i*CD/3,w=CD/3,e=.006;const a=s<0?V(0,0,-w+e*2):V(0,0,w-e*2),z=s<0?z0-e:z0-w+e;P('steel',V(s*CW,.12,z),a,V(0,.86,0),{s:1,u:i*.37+(s+1)*.21,v:.1});P('steel',V(s*CW,1.0,z),a,V(0,CH-1.0,0),{s:1,u:i*.37+.5+(s+1)*.21,v:.4})}
  for(const s of[-1,1])P('dark',V(s*(CW+.004),0,s<0?CD:0),V(0,0,s<0?-CD:CD),V(0,CH,0),{s:1,d:.3});
  P('steel',V(CW,.12,CD),V(-2*CW,0,0),V(0,.78,0),{s:1,u:.13});P('steel',V(CW,.9,CD),V(-.16,0,0),V(0,CH-.9,0),{s:1});P('steel',V(-CW+.16,.9,CD),V(-.16,0,0),V(0,CH-.9,0),{s:1,u:.6});P('steel',V(CW-.16,2.02,CD),V(-2*CW+.32,0,0),V(0,CH-2.02,0),{s:1,u:.3});
  g.box('dark',-CW,CW,0,.12,CD-.012,CD,{s:1,f:'zY',d:.5});for(const s of[-1,1])g.box('dark',s<0?-CW:CW-.012,s<0?-CW+.012:CW,0,.12,0,CD,{s:1,f:s<0?'XY':'xY',d:.5});
  g.box('trim',-.83,.83,.89,.905,CD-.022,CD-.002,{s:1,f:'zYy',d:.4});g.box('trim',-.83,.83,2.015,2.03,CD-.022,CD-.002,{s:1,f:'zyY',d:.4});for(const s of[-1,1])g.box('trim',s*.825-.008,s*.825+.008,.9,2.02,CD-.022,CD-.002,{s:1,f:'zxX',d:.4});
  // parmak
  for(const s of[-1,1]){g.tube('chrome',V(s*(CW-.055),.92,CD-.1),V(s*(CW-.055),.92,.34),.017,10,{cap:1});for(const z of[CD-.2,CD/2+.1,.45])g.tube('chrome',V(s*CW,.90,z),V(s*(CW-.055),.92,z),.008,6)}
  g.tube('chrome',V(-CW+.1,.8,CD-.055),V(CW-.1,.8,CD-.055),.017,10,{cap:1});for(const x of[-.6,.6])g.tube('chrome',V(x,.78,CD),V(x,.8,CD-.055),.008,6);
  // muri i përparmë: kthesat anash dhe sipër derës
  const D=-.05;for(const s of[-1,1]){const x=s<0?-CW:DW;P('steel',V(x,0,0),V(CW-DW,0,0),V(0,CH,0),{s:1,u:s*.4+.7});P('steel',s<0?V(-DW,0,0):V(DW,0,D),V(0,0,s<0?D:-D),V(0,DH,0),{s:1,d:1})}
  P('steel',V(-DW,DH,0),V(2*DW,0,0),V(0,CH-DH,0),{s:1,u:.2,v:.3});P('steel',V(-DW,DH,D),V(2*DW,0,0),V(0,0,-D),{s:1});
  // paneli i butonave dhe ekrani
  g.box('trim',.715,.905,.78,1.74,.0,.012,{s:1,f:'ZxXyY'});g.box('trim',-.25,.25,2.185,2.345,.0,.014,{s:1,f:'ZxXyY'});
  // tavani me panel drite
  P('white',V(-CW,CH,0),V(2*CW,0,0),V(0,0,CD),{s:1,d:.8});g.box('trim',-.62,.62,CH-.055,CH-.012,.42,1.56,{s:1,f:'xXzZ',d:.6});P('panel',V(-.61,CH-.05,.43),V(1.22,0,0),V(0,0,1.12),{fit:1,em:1,d:.4});
  g.box('dark',.80,.93,CH-.035,CH,.06,.16,{s:1,f:'xXzZ',d:.4});P('red',V(.80,CH-.035,.06),V(.13,0,0),V(0,0,.10),{fit:1,em:3,d:.4});
  // drita që hyn nga korridori kur dera është hapur (vetëm për pjekje)
  P('portal',V(-DW,.0,-.30),V(2*DW,0,0),V(0,DH,0),{nolm:1,em:2,fit:1});
  return g.pack(LM.cab)}
// ---------- korridoret
const KW=1.32,KH=2.72,KL=12.4,Z0=-.34;
function hull(g,o){ // dysheme, tavan, mure, kornizë e derës së liftit
  const L=KL+Z0;g.quad('floor',V(-KW,0,Z0),V(2*KW,0,0),V(0,0,-L),{s:o.fs||1});g.quad('floor',V(-DW-.02,0,-.03),V(2*DW+.04,0,0),V(0,0,Z0+.03),{s:o.fs||1,v:-.31/(o.fs||1),u:(KW-DW)/(o.fs||1)});g.quad('ceil',V(-KW,KH,-KL),V(2*KW,0,0),V(0,0,L),{s:o.cs||1});
  const dh=o.dado||0;for(const s of[-1,1]){const H=(m,y0,y1,S,q={})=>{let segs=[[Z0,-KL]];for(const d of o.gaps||[])if(d.s==s)segs=segs.flatMap(([a,b])=>d.z+d.w/2<a&&d.z-d.w/2>b&&y0<d.h?[[a,d.z+d.w/2],[d.z-d.w/2,b]]:[[a,b]]);for(const[a,b]of segs){const w=a-b;g.quad(m,s<0?V(-KW,y0,a):V(KW,y0,b),V(0,0,s<0?-w:w),V(0,y1-y0,0),{s:S,u:(s<0?-a:b)/S,v:y0/S,...q})}for(const d of o.gaps||[])if(d.s==s&&y0<d.h&&y1>d.h)g.quad(m,s<0?V(-KW,d.h,d.z+d.w/2):V(KW,d.h,d.z-d.w/2),V(0,0,s<0?-d.w:d.w),V(0,y1-d.h,0),{s:S,u:(s<0?-d.z-d.w/2:d.z-d.w/2)/S,v:d.h/S})};
    if(dh){H('dado',0,dh,o.ds||1);H('wall',dh,KH,o.ws||1)}else H('wall',0,KH,o.ws||1);
    // muri përreth derës së liftit
    const x0=s<0?-KW:DW+.09,w=KW-DW-.09;if(dh){g.quad('dado',V(x0+w,0,Z0),V(-w,0,0),V(0,dh,0),{s:o.ds||1});g.quad('wall',V(x0+w,dh,Z0),V(-w,0,0),V(0,KH-dh,0),{s:o.ws||1,v:dh/(o.ws||1)})}else g.quad('wall',V(x0+w,0,Z0),V(-w,0,0),V(0,KH,0),{s:o.ws||1})}
  g.quad('wall',V(DW+.09,DH+.09,Z0),V(-2*DW-.18,0,0),V(0,KH-DH-.09,0),{s:o.ws||1,v:.2});
  g.box('frame',-DW-.09,-DW,0,DH+.09,Z0-.012,-.03,{s:.7,f:'Xzx'});g.box('frame',DW,DW+.09,0,DH+.09,Z0-.012,-.03,{s:.7,f:'xzX'});g.box('frame',-DW,DW,DH,DH+.09,Z0-.012,-.03,{s:.7,f:'yzY'});g.box('dark',-DW,DW,-.012,.004,-.12,-.03,{s:.5,f:'Y',d:.5});
  if(o.skirt)for(const s of[-1,1]){const x=s<0?-KW:KW-.014;let a=Z0;for(const d of[...(o.gaps||[]).filter(d=>d.s==s).sort((p,q)=>q.z-p.z),null]){const b=d?d.z+d.w/2+.05:-KL;if(a-b>.05)g.box('skirt',x,x+.014,0,o.skirt,b,a,{s:1,f:s<0?'XY':'xY',d:.6});a=d?d.z-d.w/2-.05:0}}
  if(o.line)for(const s of[-1,1])g.box('skirt',s<0?-KW:KW-.004,s<0?-KW+.004:KW,dh-.012,dh+.012,-KL,Z0,{s:1,f:s<0?'X':'x',d:.4})}
function door(g,s,z,w,h,o={}){ // derë anësore me kornizë, e futur në mur
  const x=s*KW,i=x+s*.10,a=z+w/2,b=z-w/2,J=o.j||'jamb';if(o.open){ // dhomë e errët prapa
    const X=x+s*1.6;g.quad('void',s<0?V(X,0,a+.5):V(X,0,b-.5),V(0,0,s<0?-w-1:w+1),V(0,h+.3,0),{s:1,d:.2})}
  const lf=s<0?V(i,0,a):V(i,0,b);if(!o.open)g.quad(o.m||'door',lf,V(0,0,s<0?-w:w),V(0,h,0),{fit:1,d:1.2});
  g.box(J,Math.min(x,i),Math.max(x,i),0,h,a-.004,a,{s:1,f:'z',d:.7});g.box(J,Math.min(x,i),Math.max(x,i),0,h,b,b+.004,{s:1,f:'Z',d:.7});g.quad(J,V(Math.min(x,i),h,b),V(.1,0,0),V(0,0,w),{s:1,d:.7});
  const c=.075,t=.018,X0=s<0?x:x-t,X1=s<0?x+t:x,F=s<0?'X':'x';g.box(J,X0,X1,0,h+c,a,a+c,{s:1,f:F+'zZ',d:.7});g.box(J,X0,X1,0,h+c,b-c,b,{s:1,f:F+'zZ',d:.7});g.box(J,X0,X1,h,h+c,b,a,{s:1,f:F+'yY',d:.7});
  if(!o.open){const k=o.k||-1,kz=z+k*(w/2-.09)*1;g.tube('chrome',V(i-s*.0,1.02,kz),V(i-s*.055,1.02,kz),.011,8);g.tube('chrome',V(i-s*.05,1.02,kz),V(i-s*.05,1.02,kz-k*.12),.0105,8,{cap:1});g.box('chrome',Math.min(i,i-s*.006),Math.max(i,i-s*.006),.93,1.13,kz-.022,kz+.022,{s:1,f:F+'zZyY',d:.6})}}
const lamp=(g,z,w,l,em,m='tube')=>{g.box('trim',-w/2-.03,w/2+.03,KH-.07,KH,z-l/2-.03,z+l/2+.03,{s:1,f:'xXzZ',d:.6});g.quad(m+em,V(-w/2-.03,KH-.07,z-l/2-.03),V(w+.06,0,0),V(0,0,l+.06),{fit:1,em,d:.5});g.lamps.push([0,KH-.12,z,em])};
export function corridor(k){
  const g=new Geo(k);
  if(k=='banesa'){
    const G=[{s:-1,z:-2.35,w:.92,h:2.06},{s:1,z:-4.3,w:.92,h:2.06},{s:-1,z:-6.4,w:.92,h:2.06},{s:1,z:-8.6,w:.92,h:2.06}];hull(g,{gaps:G,dado:1.35,ws:2,ds:2,fs:1.2,cs:2.4,skirt:.09,line:1});G.forEach((d,i)=>door(g,d.s,d.z,d.w,d.h,{open:i==2,k:i%2?1:-1}));
    lamp(g,-1.9,.16,1.15,1);lamp(g,-5.4,.16,1.15,2);lamp(g,-9.2,.16,1.15,2);
    // radiator, kuti elektrike, gypa
    for(let i=0;i<9;i++)g.box('radi',KW-.13,KW-.035,.16,.74,-2.05-i*.075,-1.995-i*.075,{s:.5,f:'xzZY',d:.8});for(const y of[.2,.7])g.tube('radi',V(KW-.08,y,-1.93),V(KW-.08,y,-2.72),.022,8,{s:.5});g.tube('radi',V(KW-.06,.2,-2.78),V(KW-.06,KH,-2.78),.016,8,{s:.5});g.tube('radi',V(KW-.06,.7,-2.72),V(KW-.06,.7,-2.78),.014,6);
    g.box('meter',-KW,-KW+.12,1.42,2.0,-3.75,-3.3,{s:1,f:'XyYzZ',fit:1,d:1.2});g.tube('radi',V(-KW+.04,2.0,-3.52),V(-KW+.04,KH,-3.52),.014,6);
    g.quad('mat',V(-KW+.02,.012,-1.9),V(.46,0,0),V(0,0,-.86),{fit:1,d:.8});g.quad('mat',V(KW-.48,.012,-3.85),V(.46,0,0),V(0,0,-.86),{fit:1,d:.8});
    // fundi: dritare natën
    g.quad('wall',V(-KW,0,-KL),V(2*KW,0,0),V(0,.95,0),{s:2});g.quad('wall',V(-KW,.95,-KL),V(.5,0,0),V(0,KH-.95,0),{s:2});g.quad('wall',V(KW-.5,.95,-KL),V(.5,0,0),V(0,KH-.95,0),{s:2});g.quad('wall',V(-KW+.5,2.3,-KL),V(2*KW-1,0,0),V(0,KH-2.3,0),{s:2});g.quad('night',V(-KW+.5,.95,-KL-.08),V(2*KW-1,0,0),V(0,1.35,0),{fit:1,d:.3});for(const x of[-KW+.5,-.02,KW-.54])g.box('jamb',x,x+.04,.95,2.3,-KL-.05,-KL+.02,{s:1,f:'xXZ',d:.5});g.box('jamb',-KW+.44,KW-.44,.91,.96,-KL,-KL+.12,{s:1,f:'ZYy',d:.6})
  }
  if(k=='spital'){
    const G=[{s:1,z:-2.5,w:1.1,h:2.1},{s:-1,z:-4.9,w:1.1,h:2.1},{s:1,z:-7.4,w:1.1,h:2.1}];hull(g,{gaps:G,dado:1.5,ws:2,ds:1.2,fs:1.5,cs:2.4,line:1});G.forEach((d,i)=>door(g,d.s,d.z,d.w,d.h,{m:'hdoor',j:'frame',open:i==1,k:i?1:-1}));
    lamp(g,-1.8,.56,1.12,1,'panel');lamp(g,-5.2,.56,1.12,2,'panel');lamp(g,-8.9,.56,1.12,2,'panel');
    for(const s of[-1,1]){const x=s*(KW-.05);for(const[a,b]of s<0?[[Z0-.1,-4.2],[-5.6,-KL+.2]]:[[Z0-.1,-1.8],[-3.2,-6.7],[-8.1,-KL+.2]]){g.tube('rail',V(x,.93,a),V(x,.93,b),.021,10,{cap:1,s:.4});for(let z=a-.3;z>b;z-=1.1)g.tube('chrome',V(s*KW,.89,z),V(x,.92,z),.008,6)}}
    // karrocë pacienti
    {const x0=-KW+.12,x1=-KW+.80,z0=-3.95,z1=-2.05;g.box('cloth',x0+.03,x1-.03,.72,.83,z0+.05,z1-.05,{s:.7,f:'xXzZY',d:1.2});g.box('cloth',x0+.1,x1-.1,.83,.92,z1-.5,z1-.12,{s:.5,f:'xXzZY',d:1.2});for(const x of[x0,x1])g.tube('chrome',V(x,.68,z0),V(x,.68,z1),.016,8,{cap:1});for(const z of[z0,z1])g.tube('chrome',V(x0,.68,z),V(x1,.68,z),.016,8);for(const x of[x0+.02,x1-.02])for(const z of[z0+.25,z1-.25]){g.tube('chrome',V(x,.68,z),V(x,.14,z),.014,8);g.tube('rubber',V(x-.012,.065,z),V(x+.012,.065,z),.065,12,{cap:1,s:.2})}for(const x of[x0,x1]){for(const y of[.9,1.0])g.tube('chrome',V(x,y,z0+.4),V(x,y,z1-.5),.009,6);for(const z of[z0+.4,(z0+z1)/2,z1-.5])g.tube('chrome',V(x,.68,z),V(x,1,z),.009,6)}g.tube('chrome',V(x0+.05,.1,z1+.15),V(x0+.05,1.95,z1+.15),.011,8);g.tube('chrome',V(x0-.05,1.93,z1+.15),V(x0+.15,1.93,z1+.15),.006,6);g.box('bag',x0-.09,x0-.0,1.62,1.88,z1+.13,z1+.17,{fit:1,f:'xXzZyY'})}
    g.box('meter',KW-.10,KW,1.5,1.95,-5.35,-4.9,{fit:1,f:'xyYzZ',d:1});
    g.quad('wall',V(-KW,0,-KL),V(.32,0,0),V(0,KH,0),{s:2});g.quad('wall',V(KW-.32,0,-KL),V(.32,0,0),V(0,KH,0),{s:2});g.quad('wall',V(-KW+.32,2.15,-KL),V(2*KW-.64,0,0),V(0,KH-2.15,0),{s:2});g.quad('hdoor2',V(-KW+.32,0,-KL-.03),V(KW-.32,0,0),V(0,2.15,0),{fit:1,d:.8});g.quad('hdoor2',V(0,0,-KL-.03),V(KW-.32,0,0),V(0,2.15,0),{fit:1,f0:1,f1:-1,d:.8})
  }
  if(k=='zyra'){
    const G=[{s:-1,z:-2.9,w:.95,h:2.1},{s:1,z:-5.6,w:.95,h:2.1},{s:-1,z:-8.3,w:.95,h:2.1}];hull(g,{gaps:G,ws:2.4,fs:1,cs:2.4,skirt:.1});G.forEach((d,i)=>door(g,d.s,d.z,d.w,d.h,{m:'odoor',open:i==1,k:i?1:-1}));
    lamp(g,-1.8,.56,1.12,1,'panel');lamp(g,-5.2,.56,1.12,2,'panel');lamp(g,-8.9,.56,1.12,2,'panel');
    // xham në murin e djathtë
    g.box('trim',KW-.012,KW,.85,2.15,-4.6,-1.3,{s:1,f:'x',d:.4});g.quad('glass',V(KW-.016,.9,-4.55),V(0,0,3.2),V(0,1.2,0),{fit:1,d:.8});for(const z of[-4.6,-3.5,-2.4,-1.3])g.box('trim',KW-.03,KW,.85,2.15,z-.022,z+.022,{s:1,f:'xzZ',d:.6});for(const y of[.85,2.13])g.box('trim',KW-.03,KW,y,y+.04,-4.6,-1.3,{s:1,f:'xyY',d:.5});
    // dollap dosjesh, letra, bidon uji, tabelë
    for(let i=0;i<2;i++){g.box('cabi',-KW,-KW+.42,0,1.32,-4.55-i*.47,-4.1-i*.47,{fit:1,f:'XY zZ',d:1.1})}g.box('box',-KW+.06,-KW+.36,1.32,1.56,-4.5,-4.18,{fit:1,f:'XYzZ',d:1});
    g.box('white',KW-.36,KW-.04,0,1.0,-7.2,-6.88,{s:1,f:'xzZY',d:1});g.tube('water',V(KW-.2,1.0,-7.04),V(KW-.2,1.38,-7.04),.135,14,{cap:1});g.quad('board',V(-KW+.01,1.0,-5.9),V(0,0,-1.5),V(0,1.0,0),{fit:1,d:1});
    for(const[x,z,r]of[[.3,-2.2,.4],[-.5,-3.1,1.3],[.62,-3.6,2.2],[-.2,-4.9,.9],[.4,-6.2,2.9]]){const c=Math.cos(r),s=Math.sin(r);g.quad('sheet',V(x,.006+Math.abs(x)*.004,z),V(c*.21,0,s*.21),V(s*.297,0,-c*.297),{fit:1,d:.8})}
    g.quad('wall',V(-KW,0,-KL),V(.66,0,0),V(0,KH,0),{s:2.4});g.quad('wall',V(KW-.66,0,-KL),V(.66,0,0),V(0,KH,0),{s:2.4});g.quad('wall',V(-KW+.66,2.1,-KL),V(2*KW-1.32,0,0),V(0,KH-2.1,0),{s:2.4});g.quad('odoor',V(-KW+.66,0,-KL-.03),V(2*KW-1.32,0,0),V(0,2.1,0),{fit:1,d:.8});g.box('exit',-.2,.2,2.28,2.46,-KL,-KL+.05,{fit:1,f:'Z',em:4,d:.6})
  }
  if(k=='bodrum'){
    const G=[{s:1,z:-3.3,w:1.0,h:2.05},{s:-1,z:-6.6,w:1.5,h:2.2}];hull(g,{gaps:G,ws:2.4,fs:2.4,cs:2.4});G.forEach((d,i)=>door(g,d.s,d.z,d.w,d.h,{m:'mdoor',j:'frame',open:i==1,k:1}));
    for(const[z,e]of[[-1.9,1],[-5.4,2],[-9.2,2]]){g.tube('dark',V(0,KH,z),V(0,KH-.05,z),.07,12,{cap:1});g.tube('bulb'+e,V(0,KH-.05,z),V(0,KH-.17,z),.05,12,{cap:1});for(let i=0;i<6;i++){const t=i/6*6.283;g.tube('trim',V(Math.cos(t)*.068,KH-.04,z+Math.sin(t)*.068),V(Math.cos(t)*.068,KH-.2,z+Math.sin(t)*.068),.003,4,{d:.5})}g.lamps.push([0,KH-.2,z,e])}
    for(const[x,y,r,m]of[[-KW+.16,2.42,.085,'pipe'],[-KW+.36,2.5,.055,'pipe2'],[KW-.13,2.48,.07,'pipe2'],[KW-.11,2.3,.035,'pipe']]){g.tube(m,V(x,y,Z0),V(x,y,-KL),r,12,{s:.6});for(let z=-1.4;z>-KL;z-=2.2)g.tube('rust',V(x,y,z),V(x,y,z-.05),r+.014,12,{cap:1,s:.4})}
    g.tube('pipe',V(-KW+.16,2.42,-3.9),V(-KW+.16,0,-3.9),.085,12,{s:.6});g.tube('rust',V(-KW+.16,1.25,-3.9),V(-KW+.42,1.25,-3.9),.03,8,{cap:1,s:.3});g.tube('red2',V(-KW+.40,1.25,-3.9),V(-KW+.43,1.25,-3.9),.13,16,{cap:1,s:.3});
    g.box('meter2',KW-.24,KW,.9,1.9,-5.6,-4.9,{fit:1,f:'xyYzZ',d:1});g.box('box',KW-.6,KW-.05,0,.45,-9.6,-9,{fit:1,f:'xzZY',d:1});g.box('box',KW-.55,KW-.1,.45,.82,-9.5,-9.08,{fit:1,f:'xzZY',d:1});g.box('box',-KW+.05,-KW+.55,0,.42,-9.9,-9.4,{fit:1,f:'XzZY',d:1});
    g.quad('wall',V(-KW,0,-KL),V(2*KW,0,0),V(0,KH,0),{s:2.4,u:.3})
  }
  return g.pack(LM.kor)}
export const THEMES=['banesa','spital','zyra','bodrum'];
