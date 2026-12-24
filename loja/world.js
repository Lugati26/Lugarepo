// Lifti, dera që shtypet dhe korridoret
{
const T=THREE, R=Math.random;
function cv(w,h,f){const c=document.createElement('canvas');c.width=w;c.height=h;f(c.getContext('2d'),w,h);return c}
function ct(c,rx=1,ry=1){const t=new T.CanvasTexture(c);t.encoding=T.sRGBEncoding;t.wrapS=t.wrapT=T.RepeatWrapping;t.repeat.set(rx,ry);t.anisotropy=4;return t}
function grime(g,w,h,n,a){for(let i=0;i<n;i++){const x=R()*w,y=R()*h,r=8+R()*w*.16,q=g.createRadialGradient(x,y,0,x,y,r);q.addColorStop(0,`rgba(20,14,8,${a*R()})`);q.addColorStop(1,'rgba(20,14,8,0)');g.fillStyle=q;g.fillRect(x-r,y-r,2*r,2*r)}
  for(let i=0;i<w*h/60;i++){g.fillStyle=`rgba(${R()<.5?0:255},${R()<.5?0:240},${R()<.5?0:220},${R()*.05})`;g.fillRect(R()*w,R()*h,1+R()*2,1+R()*2)}}
function drips(g,w,h,n,c){for(let i=0;i<n;i++){const x=R()*w,l=h*(.1+R()*.5),q=g.createLinearGradient(0,0,0,l);q.addColorStop(0,c);q.addColorStop(1,'rgba(0,0,0,0)');g.fillStyle=q;g.fillRect(x,0,2+R()*9,l)}}
const TH={
  banesa:{wall(g,w,h){g.fillStyle='#8d8769';g.fillRect(0,0,w,h);g.strokeStyle='rgba(60,54,34,.35)';for(let x=0;x<w;x+=32){g.beginPath();g.moveTo(x,0);g.lineTo(x,h*.62);g.stroke();for(let y=10;y<h*.6;y+=34){g.fillStyle='rgba(66,58,34,.3)';g.beginPath();g.ellipse(x+16,y+(x%64?17:0),5,9,0,0,7);g.fill()}}
      g.fillStyle='#43301f';g.fillRect(0,h*.62,w,h*.38);g.strokeStyle='#22170d';g.lineWidth=5;for(let x=0;x<w;x+=128)g.strokeRect(x+14,h*.67,100,h*.25);g.fillStyle='#5b432c';g.fillRect(0,h*.61,w,9);g.fillStyle='#1d140c';g.fillRect(0,h*.965,w,h*.04)},
    floor(g,w,h){g.fillStyle='#4a1d1a';g.fillRect(0,0,w,h);g.strokeStyle='rgba(170,120,60,.4)';g.lineWidth=5;for(let y=0;y<h;y+=128)for(let x=0;x<w;x+=128){g.beginPath();g.moveTo(x+64,y+8);g.lineTo(x+120,y+64);g.lineTo(x+64,y+120);g.lineTo(x+8,y+64);g.closePath();g.stroke()}},lamp:'#ffd9a0',door:'#3a2416',fog:'#080604',fr:.9},
  spital:{wall(g,w,h){g.fillStyle='#a9b3a8';g.fillRect(0,0,w,h);g.fillStyle='#5f7d74';g.fillRect(0,h*.52,w,h*.4);g.strokeStyle='rgba(20,40,36,.4)';g.lineWidth=2;for(let y=h*.52;y<h*.92;y+=34)for(let x=0;x<w;x+=34)g.strokeRect(x,y,34,34);g.fillStyle='#39433f';g.fillRect(0,h*.92,w,h*.08)},
    floor(g,w,h){for(let y=0;y<4;y++)for(let x=0;x<4;x++){g.fillStyle=(x+y)%2?'#7c8781':'#99a29a';g.fillRect(x*w/4,y*h/4,w/4,h/4)}},lamp:'#cfeee2',door:'#6f8580',fog:'#050a09',fr:.32},
  zyra:{wall(g,w,h){g.fillStyle='#8b8d92';g.fillRect(0,0,w,h);g.fillStyle='rgba(30,34,44,.5)';for(let x=0;x<w;x+=170)g.fillRect(x,0,4,h);g.fillStyle='#3b4050';g.fillRect(0,h*.94,w,h*.06)},
    floor(g,w,h){g.fillStyle='#343a46';g.fillRect(0,0,w,h);for(let i=0;i<14000;i++){g.fillStyle=R()<.5?'rgba(255,255,255,.05)':'rgba(0,0,0,.16)';g.fillRect(R()*w,R()*h,3,2)}},lamp:'#dfe8ff',door:'#4a3b30',fog:'#05060a',fr:.95},
  bodrum:{wall(g,w,h){g.fillStyle='#76716a';g.fillRect(0,0,w,h);g.strokeStyle='rgba(20,18,14,.55)';g.lineWidth=3;for(let y=0,r=0;y<h;y+=64,r++)for(let x=(r%2)*-64;x<w;x+=128)g.strokeRect(x,y,128,64);drips(g,w,h,14,'rgba(92,44,16,.55)')},
    floor(g,w,h){g.fillStyle='#4d4a45';g.fillRect(0,0,w,h)},lamp:'#ffb877',door:'#5a2f22',fog:'#060403',fr:.42}
};
class World{
  constructor(el){
    this.r=new T.WebGLRenderer({canvas:el,antialias:true,powerPreference:'high-performance'});
    const r=this.r;r.outputEncoding=T.sRGBEncoding;r.toneMapping=T.ACESFilmicToneMapping;r.toneMappingExposure=1.05;r.shadowMap.enabled=true;r.shadowMap.type=T.PCFSoftShadowMap;
    this.pr=Math.min(devicePixelRatio||1,1.75);r.setPixelRatio(this.pr);
    this.s=new T.Scene();this.s.fog=new T.FogExp2('#080604',.13);this.s.background=new T.Color('#030202');
    this.c=new T.PerspectiveCamera(70,1,.04,40);this.c.position.set(0,1.6,1.72);this.s.add(this.c);
    this.cache={};this.door=1;this.shake=0;this.aim=new T.Vector2();this.aimS=new T.Vector2();this.yaw=0;this.yawS=0;this.power=1;this.powerT=1;this.hallP=1;this.t=0;this.gap=0;this.jam=null;this.off=[0,0];this.flyT=0;
    this.env();this.cabin();this.hall=new T.Group();this.s.add(this.hall);this.lights();this.size();addEventListener('resize',()=>this.size());
  }
  env(){const s=new T.Scene(),b=(c,x,y,z,w,h)=>{const m=new T.Mesh(new T.PlaneGeometry(w,h),new T.MeshBasicMaterial({color:new T.Color(c).multiplyScalar(4),side:T.DoubleSide}));m.position.set(x,y,z);m.lookAt(0,0,0);s.add(m)};
    s.background=new T.Color('#0d0b0a');b('#ffe6c0',0,3,0,2.4,1);b('#4e6a7a',-3,.5,-2,1,2.5);b('#6b3d28',3,0,2,1,2);const p=new T.PMREMGenerator(this.r);this.s.environment=p.fromScene(s,.03).texture;this.s.environment&&(this.envI=1);p.dispose()}
  steel(w,h,dark=1){return cv(w,h,(g)=>{g.fillStyle=`rgb(${140*dark|0},${136*dark|0},${128*dark|0})`;g.fillRect(0,0,w,h);for(let i=0;i<w*2.4;i++){const v=R()<.5?0:245;g.fillStyle=`rgba(${v},${v},${v},${R()*.07})`;g.fillRect(R()*w,0,1,h)}
    grime(g,w,h,26,.3);for(let i=0;i<34;i++){g.strokeStyle=`rgba(${R()<.6?235:20},${R()<.6?230:18},220,${R()*.32})`;g.lineWidth=.5+R();const x=R()*w,y=h*.3+R()*h*.7;g.beginPath();g.moveTo(x,y);g.lineTo(x+(R()-.5)*90,y+(R()-.5)*50);g.stroke()}})}
  cabin(){
    const g=this.cab=new T.Group();this.s.add(g);const W=1.9,H=2.45,D=2.1,M=(o)=>new T.MeshStandardMaterial(o);
    const st=M({map:ct(this.steel(512,512,.62)),roughness:.42,metalness:.75}),dk=M({color:'#1b1917',roughness:.6,metalness:.5});
    const add=(w,h,d,x,y,z,m)=>{const b=new T.Mesh(new T.BoxGeometry(w,h,d),m);b.position.set(x,y,z);b.receiveShadow=true;g.add(b);return b};
    const wood=M({map:ct(cv(512,512,(q,w,h)=>{q.fillStyle='#4b2d1a';q.fillRect(0,0,w,h);for(let i=0;i<260;i++){q.strokeStyle=`rgba(${R()<.5?16:120},${R()<.5?8:70},${R()<.5?4:36},.2)`;q.beginPath();const x=R()*w;q.moveTo(x,0);q.bezierCurveTo(x+12*R(),h*.3,x-12*R(),h*.6,x,h);q.stroke()}grime(q,w,h,22,.5)})),roughness:.45});
    for(const s of[-1,1]){add(.05,1.35,D,s*W/2,1.72,D/2,wood);add(.05,1,D,s*W/2,.52,D/2,st);add(.07,.05,D,s*(W/2-.02),1.04,D/2,dk);
      const rail=new T.Mesh(new T.CylinderGeometry(.02,.02,D-.4,10),M({color:'#b59a62',metalness:1,roughness:.25}));rail.rotation.x=Math.PI/2;rail.position.set(s*(W/2-.08),.94,D/2);g.add(rail)}
    add(W,H,.05,0,H/2,D,wood);
    add(W,.05,D,0,0,D/2,M({map:ct(cv(512,512,(q,w,h)=>{q.fillStyle='#35322d';q.fillRect(0,0,w,h);for(let y=0;y<16;y++)for(let x=0;x<16;x++){q.fillStyle='rgba(160,150,130,.18)';q.save();q.translate(x*32+16,y*32+16);q.rotate((x+y)%2?.78:-.78);q.fillRect(-11,-3,22,6);q.restore()}grime(q,w,h,30,.7)})),roughness:.6,metalness:.4})).position.y=-.025;
    add(W,.05,D,0,H,D/2,dk);this.lampM=M({color:'#fff',emissive:'#ffdca8',emissiveIntensity:1.6});add(.9,.02,.5,0,H-.03,D/2,this.lampM);
    // korniza e derës
    const ow=1.12,oh=2.12;for(const s of[-1,1])add((W-ow)/2,H,.1,s*(ow/2+(W-ow)/4),H/2,.03,st);add(ow,H-oh,.1,0,oh+(H-oh)/2,.03,st);
    // ekrani i katit
    this.dc=cv(256,96,()=>{});this.dt=new T.CanvasTexture(this.dc);const d=new T.Mesh(new T.PlaneGeometry(.42,.158),new T.MeshBasicMaterial({map:this.dt,toneMapped:false}));d.position.set(0,oh+.17,.086);g.add(d);
    // paneli me butona
    const p=add(.03,.95,.26,W/2-.04,1.35,.42,M({color:'#8b8577',metalness:.9,roughness:.35}));for(let i=0;i<14;i++){const b=new T.Mesh(new T.CylinderGeometry(.019,.019,.02,14),M({color:'#d9d2c0',roughness:.4,emissive:'#ff7a30',emissiveIntensity:i==3?.9:0}));b.rotation.z=Math.PI/2;b.position.set(W/2-.06,1.7-(i>>1)*.09,.36+(i%2)*.11);g.add(b)}
    // fletët e derës
    this.dm=M({map:ct(this.steel(512,1024,.95)),roughness:.36,metalness:.82,side:T.DoubleSide});this.leaf=[];
    for(const s of[-1,1]){const q=new T.Group(),geo=new T.PlaneGeometry(.57,oh,20,56),f=new T.Mesh(geo,this.dm);f.castShadow=true;f.receiveShadow=true;q.add(f);const e=new T.Mesh(new T.BoxGeometry(.012,oh,.035),dk);e.position.x=-s*.279;e.position.z=-.012;q.add(e);q.position.set(s*.285,oh/2,-.045);q.userData={s,f,base:geo.attributes.position.array.slice()};g.add(q);this.leaf.push(q)}
    // prapavija jashtë hapjes
    this.shaft=new T.Mesh(new T.PlaneGeometry(3,3),new T.MeshBasicMaterial({color:'#000'}));this.shaft.position.set(0,1.2,-.09);this.shaft.visible=false;this.s.add(this.shaft);
    this.show('–');
  }
  resetDoor(){for(const q of this.leaf){const a=q.userData.f.geometry.attributes.position;a.array.set(q.userData.base);a.needsUpdate=true;q.userData.f.geometry.computeVertexNormals();q.rotation.set(0,0,0);q.position.z=-.045;q.position.y=1.06}this.gap=0;this.broken=0}
  dent(p){ // p: 0..1 fuqia; dera shtypet nga jashtë brenda
    const q=this.leaf[R()<.5?0:1],s=q.userData.s,x0=-s*(.02+R()*.2),y0=-.25+R()*.75,r=.1+R()*.1,d=.03+.075*p,a=q.userData.f.geometry.attributes.position;
    for(let i=0;i<a.count;i++){const x=a.getX(i)-x0,y=a.getY(i)-y0,l=Math.hypot(x,y*.8)/r;if(l<3)a.setZ(i,Math.min(a.getZ(i)+d*Math.exp(-l*l*.9)*(1+.35*Math.sin(x*70+y*50))-.006*Math.exp(-((l-1.6)**2)*4),.17))}
    a.needsUpdate=true;q.userData.f.geometry.computeVertexNormals();
  }
  show(f,arrow=''){const g=this.dc.getContext('2d');g.fillStyle='#0a0302';g.fillRect(0,0,256,96);g.fillStyle='#ff4a24';g.shadowColor='#ff2a00';g.shadowBlur=12;g.font='700 76px "Saira Semi Condensed",sans-serif';g.textAlign='center';g.textBaseline='middle';g.fillText(f,arrow?146:128,52);if(arrow){g.beginPath();g.moveTo(34,34);g.lineTo(82,34);g.lineTo(58,68);g.fill()}g.shadowBlur=0;this.dt.needsUpdate=true}
  lights(){
    this.cabL=new T.PointLight('#ffd9a8',.75,4.5,1.6);this.cabL.position.set(0,2.25,1.05);this.s.add(this.cabL);
    this.key=new T.SpotLight('#ffe2b8',1.5,7,.95,.9,1.4);this.key.position.set(0,2.3,.75);this.key.target.position.set(0,.9,-1.6);this.s.add(this.key,this.key.target);
    this.torch=new T.SpotLight('#fff3dc',2.6,17,.36,.55,1.15);this.torch.position.set(.28,1.35,1.5);this.torch.castShadow=true;this.torch.shadow.mapSize.set(1024,1024);this.torch.shadow.bias=-.0012;this.torch.shadow.normalBias=.012;this.torch.shadow.camera.near=.3;this.torch.shadow.camera.far=16;this.torch.shadow.radius=3;this.s.add(this.torch,this.torch.target);
    this.hl=[-2.9,-8.2].map(z=>{const l=new T.PointLight('#fff',1,7.5,1.5);l.position.set(0,2.3,z);this.s.add(l);return l});
    this.amb=new T.HemisphereLight('#58626c','#1a120c',.13);this.s.add(this.amb);
  }
  build(name,floor){
    while(this.hall.children.length)this.hall.remove(this.hall.children[0]);
    this.name=name;const h=TH[name],k=this.cache[name]||(this.cache[name]=(()=>{
      const L=c=>new T.Color(c).convertSRGBToLinear(),m=(f,rx,ry,ro,n,dr)=>new T.MeshStandardMaterial({map:ct(cv(512,512,(g,w,q)=>{f(g,w,q);grime(g,w,q,n,.75);if(dr)drips(g,w,q,dr,'rgba(26,18,8,.5)')}),rx,ry),roughness:ro});
      return{w:m(h.wall,5.5,1,.8,34,7),f:m(h.floor,2,11,name=='spital'?.28:.7,30),c:m((g,w,q)=>{g.fillStyle=name=='bodrum'?'#3f3b36':'#77756c';g.fillRect(0,0,w,q);if(name!='bodrum'){g.strokeStyle='#2c2a26';g.lineWidth=5;g.strokeRect(0,0,w,q)}},4,24,.95,22),d:new T.MeshStandardMaterial({color:L(h.door),roughness:.55}),fr:new T.MeshStandardMaterial({color:L('#3a342d'),roughness:.6}),bl:new T.MeshBasicMaterial({color:'#000'}),me:new T.MeshStandardMaterial({color:'#a08c5a',metalness:1,roughness:.3}),box:new T.MeshStandardMaterial({color:L('#8a6a45'),roughness:.9}),
        lampM:[0,1,2].map(()=>new T.MeshStandardMaterial({color:'#222',emissive:h.lamp,emissiveIntensity:2}))}})());
    this.k=k;const W=2.5,H=2.55,L=15,g=this.hall,add=(geo,m,x,y,z,sh)=>{const b=new T.Mesh(geo,m);b.position.set(x,y,z);b.receiveShadow=true;b.castShadow=!!sh;g.add(b);return b},B=(w,h,d)=>new T.BoxGeometry(w,h,d);
    for(const s of[-1,1])add(new T.PlaneGeometry(L,H),k.w,s*W/2,H/2,-L/2-.1).rotation.y=-s*Math.PI/2;
    add(new T.PlaneGeometry(W,L),k.f,0,0,-L/2-.1).rotation.x=-Math.PI/2;add(new T.PlaneGeometry(W,L),k.c,0,H,-L/2-.1).rotation.x=Math.PI/2;
    add(new T.PlaneGeometry(W,H),k.bl,0,H/2,-L);
    const rs=n=>{const x=Math.sin(floor*77.7+n*13.1)*4375.5;return x-Math.floor(x)};
    for(let i=0;i<5;i++)for(const s of[-1,1]){const z=-2.2-i*2.6-(s>0?.5:0),op=rs(i*2+s)>.72;
      add(B(.06,2.12,1),k.fr,s*(W/2-.005),1.06,z);if(op){add(B(.07,2,.86),k.bl,s*(W/2-.008),1,z);const d=add(B(.05,2,.86),k.d,s*(W/2-.36),1,z-.42,1);d.rotation.y=s*1.15}else{add(B(.08,2,.86),k.d,s*(W/2-.012),1,z);const kn=add(new T.SphereGeometry(.032,10,8),k.me,s*(W/2-.075),1,z+.33)}}
    for(let i=0;i<3;i++){add(B(.95,.05,.16),k.fr,0,H-.03,-2.9-i*3.6);add(B(.88,.04,.1),k.lampM[i],0,H-.06,-2.9-i*3.6)}
    const ex=add(new T.PlaneGeometry(.62,.24),new T.MeshBasicMaterial({map:ct(cv(256,100,(q,w,h)=>{q.fillStyle='#06351c';q.fillRect(0,0,w,h);q.fillStyle='#9dffc4';q.font='700 66px "Saira Semi Condensed",sans-serif';q.textAlign='center';q.fillText('DALJE',w/2,74)}))}),0,2.2,-11.5);
    const nb=add(new T.PlaneGeometry(.34,.34),new T.MeshStandardMaterial({map:ct(cv(128,128,(q)=>{q.fillStyle='#d8d0ba';q.fillRect(0,0,128,128);q.fillStyle='#1c1814';q.font='700 84px "Saira Semi Condensed",sans-serif';q.textAlign='center';q.fillText(floor,64,95)})),roughness:.6}),-W/2+.01,1.65,-1.15);nb.rotation.y=Math.PI/2;
    for(let i=0;i<5;i++)if(rs(i+30)>.35){const s=rs(i+40)>.5?1:-1,w=.28+rs(i+50)*.25,b=add(B(w,w*.8,w),k.box,s*(W/2-.24),w*.4,-3.4-i*2.1,1);b.rotation.y=rs(i)*3}
    if(name=='bodrum')for(const x of[-.9,-.7,.95]){const p=add(new T.CylinderGeometry(.05,.05,L,10),k.fr,x,H-.12,-L/2,0);p.rotation.x=Math.PI/2}
    this.hl.forEach(l=>l.color.set(h.lamp));this.s.fog.color.set(h.fog);this.fr=h.fr;this.hallP=1;
  }
  dawn(){this.build('spital',0);this.s.fog.color.set('#e9c9a0');this.s.fog.density=.09;this.s.background.set('#e9c9a0');const m=new T.MeshBasicMaterial({color:'#ffe9c4',fog:false,toneMapped:false}),b=new T.Mesh(new T.PlaneGeometry(2.5,2.55),m);b.position.set(0,1.27,-9);this.hall.add(b);const d=new T.PointLight('#ffd9a0',4,16,1);d.position.set(0,1.6,-7);this.hall.add(d);this.fr=1}
  size(){const w=innerWidth,h=innerHeight,a=w/h;this.r.setSize(w,h,false);this.c.aspect=a;this.c.fov=this.bf=a<.62?74:a<1?68:58;this.c.updateProjectionMatrix()}
  frame(dt){
    this.t+=dt;const t=this.t,k=1-Math.exp(-dt*7);
    this.power+=(this.powerT-this.power)*Math.min(1,dt*14);this.aimS.lerp(this.aim,k);this.yawS+=(this.yaw-this.yawS)*(1-Math.exp(-dt*3));this.shake=Math.max(0,this.shake-dt*2.2);
    this.zs=(this.zs||0)+((this.zoom||0)-(this.zs||0))*(1-Math.exp(-dt*2.2));const z=this.zs,zp=z*Math.atan2((this.headY||1.6)-.18-1.6,1.9);this.c.fov=this.bf*(1-.36*z);this.c.updateProjectionMatrix();
    const s=this.shake*this.shake*.07;this.c.position.set((R()-.5)*s,1.6+(R()-.5)*s+Math.sin(t*1.5)*.006+(this.ride?(R()-.5)*.004:0),1.72-.42*z+(this.push||0));
    this.c.rotation.set(-.055*(1-z)+zp+this.aimS.y*.1*(1-z*.5)+(R()-.5)*s*.5+(this.pitch||0),-this.aimS.x*.16+this.yawS,(R()-.5)*s*.4,'YXZ');
    const tn=Math.tan(this.c.fov*Math.PI/360);va.set(this.aimS.x*tn*this.c.aspect*.95,this.aimS.y*tn*.95,-1).normalize().applyEuler(this.c.rotation);this.torch.target.position.copy(this.c.position).addScaledVector(va,5);
    this.torch.target.updateMatrixWorld();
    const gl=R()<.012?.5:1;const nr=this.scare?4.2:this.door>.7?1.3:Math.min(this.near||6,7);this.ti=(this.ti??1)+(Math.min(2.7,.22+nr*.36)-(this.ti??1))*(1-Math.exp(-dt*(this.scare?16:5)));this.torch.intensity=this.ti*(this.torchOn===0?0:1)*gl;
    if(this.scare){this.cabL.position.set(.25,1.95,1.75);this.cabL.intensity=1.5}else{this.cabL.position.set(0,2.25,1.05);this.cabL.intensity=.75*this.power}this.key.intensity=.62*this.power*(.3+.7*(1-this.door));this.lampM.emissiveIntensity=1.7*this.power;this.amb.intensity=.04+.07*this.power;
    // dritat e korridorit prishen
    const f=i=>{const n=Math.sin(t*(3.1+i))*Math.sin(t*(7.7+i*2.3)+i)+Math.sin(t*23+i*9)*.35;return this.fr>.8?(n>1.05?.15:1):(n>this.fr?1:.1)};
    const e0=f(0)*this.hallP,e1=f(1)*this.hallP;this.hl[0].intensity=.4*e0;this.hl[1].intensity=.42*e1;if(this.k){this.k.lampM[0].emissiveIntensity=2.2*e0;this.k.lampM[1].emissiveIntensity=2.2*e1;this.k.lampM[2].emissiveIntensity=1.2*e1}
    // dera
    if(!this.broken)for(const q of this.leaf){const s=q.userData.s,o=(1-this.door)*.56+this.gap*.5;q.position.x=s*(.285+o);q.position.z=-.045+(this.off[0]>0?this.off[0]*.05:0)}
    else{this.flyT+=dt;for(const q of this.leaf){const s=q.userData.s,a=Math.min(1,this.flyT*2.6);q.position.set(s*(.285+a*.42),1.06-a*a*.35,-.045+a*.55);q.rotation.set(-a*.5,-s*a*1.25,s*a*.45)}}
    this.off[0]*=Math.exp(-dt*16);
    this.r.render(this.s,this.c);
  }
}
const va=new T.Vector3();
window.World=World;
}
