// Zekri: plisi i bardhë dhe mustaqet
import * as T from 'three';
import {onBone} from './gjeli.js';
export function zekri(p){
  const P=p.h.parts.find(q=>q.k=='head').g.attributes.position,geos=[],H=onBone(p,'Head');let top=-9,nose=-9,ny=0;
  for(let i=0;i<P.count;i++)if(Math.abs(P.getX(i))<.02){top=Math.max(top,P.getY(i));if(P.getZ(i)>nose&&P.getY(i)>1.4){nose=P.getZ(i);ny=P.getY(i)}}
  const mat=o=>{const m=new T.MeshStandardMaterial(o);p.mats.push(m);return m},add=(g,m)=>{geos.push(g);const x=new T.Mesh(g,m);x.castShadow=x.receiveShadow=true;x.frustumCulled=false;H.add(x);return x};
  // plisi: gjysmë veze prej leshi, sipas gjerësisë së kokës
  const yb=top-.062;let wx=0,z0=9,z1=-9;for(let i=0;i<P.count;i++)if(Math.abs(P.getY(i)-yb)<.012){wx=Math.max(wx,Math.abs(P.getX(i)));z0=Math.min(z0,P.getZ(i));z1=Math.max(z1,P.getZ(i))}
  const pr=[[.93,.004],[1.0,0],[1.035,.006],[1.03,.03],[1.0,.058],[.92,.086],[.78,.108],[.56,.124],[.3,.132],[0,.134]].map(([x,y])=>new T.Vector2(x,y)),g=new T.LatheGeometry(new T.SplineCurve(pr).getPoints(36),48),q=g.attributes.position;
  for(let i=0;i<q.count;i++){const x=q.getX(i),y=q.getY(i),z=q.getZ(i),n=Math.sin(x*23+y*90)*Math.sin(z*19+y*60)*.0009;q.setXYZ(i,x*(wx+.006+n),y+n,z*((z1-z0)/2+.007+n))}g.computeVertexNormals();
  const cap=add(g,mat({color:'#b9b3a4',roughness:.97,side:T.DoubleSide}));cap.position.set(0,yb,(z0+z1)/2);cap.scale.y=.84;cap.rotation.x=-.07;
  // mustaqet: fije që ndjekin buzën e sipërme
  const sf=(x,y)=>{let b=-9;for(let i=0;i<P.count;i++)if(Math.abs(P.getX(i)-x)<.007&&Math.abs(P.getY(i)-y)<.007)b=Math.max(b,P.getZ(i));return b>-9?b:nose-.03},pos=[],col=[],ix=[],rnd=(a,b)=>a+Math.random()*(b-a);
  for(const s of[-1,1])for(let i=0;i<150;i++){const u=Math.random(),x0=s*(.001+u*.024),y0=ny-.016-rnd(0,.008)-u*.003,L=rnd(.012,.019)+u*.004,b=pos.length/3,c=Math.random()<.3?.11:.022,zz=sf(x0,y0),ze=sf(x0+s*L*.8,y0-L*.6);
    for(let k=0;k<=4;k++){const t=k/4,x=x0+s*L*.85*t,y=y0-L*(.25+u*.2)*t-L*.3*t*t,z=zz+(ze-zz)*t+.0015+.005*Math.sin(t*2.6)*rnd(.7,1.2),w=.0011*(1-t*.75);pos.push(x,y-w,z,x,y+w,z);for(let j=0;j<2;j++)col.push(c,c*.88,c*.76);if(k<4){const a=b+k*2;ix.push(a,a+1,a+2,a+2,a+1,a+3)}}}
  const m=new T.BufferGeometry();m.setAttribute('position',new T.Float32BufferAttribute(pos,3));m.setAttribute('color',new T.Float32BufferAttribute(col,3));m.setIndex(ix);m.computeVertexNormals();add(m,mat({roughness:.7,side:T.DoubleSide,vertexColors:true}));
  const d0=p.dispose.bind(p);p.dispose=()=>{if(!p.gone)geos.forEach(g=>g.dispose());d0()};return p}
