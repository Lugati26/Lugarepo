// Strategi: shamia vjollcë rreth ballit, me nyje e bishta prapa
import * as T from 'three';
import {onBone} from './lugati.js';
export function strategi(p){
  const src=p.h.parts.filter(q=>q.k=='head'||q.k=='opacity').map(q=>q.g.attributes.position),geos=[],H=onBone(p,'Head'),V=(x,y,z)=>new T.Vector3(x,y,z);
  let top=-9,z0=9,z1=-9;for(const P of src)for(let i=0;i<P.count;i++)top=Math.max(top,P.getY(i));const y0=top-.083,hw=.021;
  {const P=src[0];for(let i=0;i<P.count;i++)if(Math.abs(P.getY(i)-y0)<.015){z0=Math.min(z0,P.getZ(i));z1=Math.max(z1,P.getZ(i))}}const zc=(z0+z1)/2,NA=96,NR=8;
  const mid=a=>y0+.012*Math.cos(a); // pak më lart mbi ballë
  // rrezja e kokës bashkë me flokët, që brezi të shtrihet fort përreth
  const rad=(a,y)=>{let r=0;for(const P of src)for(let i=0;i<P.count;i++){if(Math.abs(P.getY(i)-y)>.009)continue;const x=P.getX(i),z=P.getZ(i)-zc;if(Math.cos(Math.atan2(x,z)-a)>.992)r=Math.max(r,Math.hypot(x,z))}return r||.08};
  const G=[];for(let k=0;k<=NR;k++){let r=[];for(let j=0;j<NA;j++){const a=j/NA*Math.PI*2;r.push(rad(a,mid(a)+hw*(k/NR*2-1)))}for(let q=0;q<4;q++)r=r.map((v,j)=>(r[(j+NA-1)%NA]+2*v+r[(j+1)%NA])/4);G.push(r)}
  const cv=document.createElement('canvas');cv.width=512;cv.height=128;const c=cv.getContext('2d');c.fillStyle='#5d2a8c';c.fillRect(0,0,512,128);for(let i=0;i<2600;i++){c.fillStyle=`rgba(${Math.random()<.5?'0,0,0':'255,190,170'},.05)`;c.fillRect(Math.random()*512,Math.random()*128,1+Math.random()*7,1)}
  c.strokeStyle=c.fillStyle='#e6ddcb';c.lineWidth=2.5;for(let x=32;x<512;x+=64){c.save();c.translate(x,64);c.rotate(x%128?.6:-.6);c.beginPath();c.ellipse(0,0,10,19,0,0,7);c.stroke();c.beginPath();c.ellipse(0,2,4,9,0,0,7);c.fill();for(let k=0;k<8;k++){c.beginPath();c.arc(Math.cos(k*.785)*17,Math.sin(k*.785)*27,1.8,0,7);c.fill()}c.restore()}for(const y of[10,118]){c.setLineDash([9,6]);c.beginPath();c.moveTo(0,y);c.lineTo(512,y);c.stroke()}
  const tx=new T.CanvasTexture(cv);tx.colorSpace=T.SRGBColorSpace;tx.wrapS=T.RepeatWrapping;tx.anisotropy=4;const m=new T.MeshStandardMaterial({map:tx,color:'#ffffff',roughness:.9,side:T.DoubleSide});p.mats.push(m);
  const add=(pos,uv,ix)=>{const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(pos,3));g.setAttribute('uv',new T.Float32BufferAttribute(uv,2));g.setIndex(ix);g.computeVertexNormals();geos.push(g);const x=new T.Mesh(g,m);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;H.add(x);return x};
  {const pos=[],uv=[],ix=[];for(let k=0;k<=NR;k++)for(let j=0;j<=NA;j++){const a=j/NA*Math.PI*2,t=k/NR*2-1,back=Math.max(0,-Math.cos(a)),n=.0011*Math.sin(t*7+Math.sin(a*3)*2)+.0006*Math.sin(a*23+t*4),R=G[k][j%NA]+.0032+(1-t*t)*.0022+n,y=mid(a)+hw*t*(1-back*back*.35);pos.push(Math.sin(a)*R,y,zc+Math.cos(a)*R);uv.push(j/NA*3,k/NR)}
    for(let k=0;k<NR;k++)for(let j=0;j<NA;j++){const a=k*(NA+1)+j,b=a+NA+1;ix.push(a,a+1,b,b,a+1,b+1)}add(pos,uv,ix)}
  const zb=zc-G[NR/2][NA/2]-.004,yb=mid(Math.PI);{const g=new T.SphereGeometry(1,14,10);g.scale(.014,.012,.009);geos.push(g);const k=new T.Mesh(g,m);k.position.set(0,yb,zb-.003);k.castShadow=true;H.add(k)}
  for(const s of[-1,1]){const pos=[],uv=[],ix=[],M=10;for(let i=0;i<=M;i++){const t=i/M,w=.006+.013*t,o=V(s*(.006+.03*t),yb-.115*t,zb-.006-.016*Math.sin(t*2.6));for(const e of[-1,1]){pos.push(o.x+e*w*.9,o.y+e*s*w*.35,o.z+Math.sin(t*9+e)*.003);uv.push((e+1)*.12,t)}if(i<M){const a=i*2;ix.push(a,a+1,a+2,a+2,a+1,a+3)}}add(pos,uv,ix)}
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone){geos.forEach(g=>g.dispose());tx.dispose()}d0()};return p}
