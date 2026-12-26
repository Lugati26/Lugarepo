// Si u krye loja: fundi, shenjat që fitohen dhe loja e ditës me rezultatin për shokët
import * as T from 'three';
import {H,Z,FUND,SHENJA,N0,NP,fitimet,fundet,fito,fundi,dita,sot,data,ruajDiten,rezultati} from './rregulla.js';
const $=i=>document.getElementById(i),V=(x=0,y=0,z=0)=>new T.Vector3(x,y,z),cl=(x,a,b)=>x<a?a:x>b?b:x,el=(n,k,t)=>{const e=document.createElement(n);if(k)e.className=k;if(t!=null)e.textContent=t;return e},em=id=>H[id][0];
const FAQJA='https://lugati26.github.io/Lugarepo/',lidh=L=>L.length<2?L.join(''):L.slice(0,-1).join(', ')+' dhe '+L.at(-1),disa=L=>L.length<4?lidh(L):L.slice(0,3).join(', ')+' dhe '+(L.length-3)+(L.length>4?' të tjerë':' tjetër');
// 24 katet në katrorë: vendim i mirë, gabim, kat pa u arritur
const katroret=h=>{const d=el('div','ktr'),m=[...h].filter(c=>c=='1').length;d.setAttribute('role','img');d.setAttribute('aria-label',m+' vendime të mira, '+(h.length-m)+' gabime');for(let i=0;i<N0;i++)d.append(el('i',h[i]=='1'?'m':h[i]=='0'?'g':''));return d};
const siShkoi=q=>q.w?q.n+' nga '+NP+' të shpëtuar, dera '+q.hp+'%':'U ndale në katin '+q.k;

export function perfundimi(L){
  const{W,S,sleep,until,talk,zo,rnd,buzz}=L,B=$('shj'),R=[];let td=0;
  // ---------- shenjat
  const shto=k=>{const G=L.G;if(!fito(k))return false;(G.fit??=[]).push(k);return true};
  // ---------- cili fund: kush doli, kush mbeti jashtë dhe a gënjeu dikush
  function fitorja(){const G=L.G,inf=G.saved.filter(id=>G.inf[id]),A=G.shk.filter(x=>x.ok).map(x=>x.id),dol=[...G.saved.filter(id=>!G.inf[id]),...A],n=dol.length,J=[...new Set(G.jashte.map(x=>x.id))].filter(id=>H[id]&&!dol.includes(id)&&!inf.includes(id)),fal=(G.fal||[]).filter(id=>dol.includes(id)),mb=NP-n;
    const k=inf.length?'infekt':n>=NP?'krejt':!n?'vetem':J.length>=5?'pas':A.length>=5?'shkallet':fal.length?'falje':n>7?'mire':'humbje';
    const why={infekt:lidh(inf.map(em))+(inf.length>1?' e fshihnin kafshimin.':' e fshihte kafshimin.'),krejt:'Asnjë njeri nuk mbeti lart.',vetem:'Dielli po lind, po askush nuk doli me ty.',pas:disa(J.map(em))+' trokitën kot. Tash po vijnë pas jush.',shkallet:disa(A.map(em))+' zbritën vetë dhe arritën te dalja.',falje:fal.length&&em(fal[0])+' gënjeu për kafshimin. E shërove dhe doli gjallë.'}[k]||'Dielli po lind. '+(mb==1?'Një njeri nuk doli.':mb+' njerëz nuk dolën.');
    return{k,why,n,inf,A,J,fal}}
  // ---------- skena te dera e jashtme. fig: figura e dikujt nga grupi; PJ: ata që mbetën jashtë; mes: sa larg nga mesi rri pamja
  async function skena(F,{r,me,grup,PJ,mes}){const pas=L.pas,C=W.pos,hud=$('hud'),fig=id=>grup.find(p=>p.e?.id==id),nd=V();hud.classList.add('fund');hud.hidden=false;
    // kamera afrohet te fytyra e dikujt
    const afro=(p,zm)=>{p.b.Head.getWorldPosition(nd);const dx=nd.x-C.x,dz=nd.z-C.z;let y=Math.atan2(-dx,-dz);if(y<0)y+=Math.PI*2;W.yaw=y+mes*(1-.36*zm);W.pitch=Math.atan2(nd.y+.02-C.y,Math.hypot(dx,dz));W.zoom=zm};
    // dhe hyn m metra më afër, që të shihet mirë çka po ndodh
    const ofro=(p,m,s)=>{const a=C.clone(),d=p.b.Head.getWorldPosition(V()).sub(C);d.y=0;d.normalize().multiplyScalar(m);d.y=(1.95-a.y)*.75;let t=0;return until(dt=>{t+=dt;const k=cl(t/s,0,1);C.copy(a).addScaledVector(d,k*k*(3-2*k));afro(p,1);return k>=1})};
    const thuaj=async(k,o=.2)=>{const l=await pas(S.say('ti',k,{k:1,g:1.2}),r);if(l){me.say(l);L.sub('Ti',l.t,l.d+.9);await sleep(l.d+o)}};
    if(F.n||F.inf.length)await thuaj('end2',.7);else await sleep(1);
    if(F.k=='infekt'){const p=fig(F.inf[0]);if(p){S.loop('dawn',.14,1.4);S.loop('dread',.34,1.4);L.BR.kollitu(p.e.id,p).catch(()=>{});await sleep(.8);ofro(p,.95,1.5).catch(()=>{});await sleep(.3);p.b.Head.getWorldPosition(nd);const s=nd.clone();for(const q of[...grup,me])if(!F.inf.includes(q.e?.id)){q.look=s;q.face={browUp:.9,wide:.6,frown:.5,jaw:.12}}
        L.BR.pamja(p,3);p.face={jaw:.05,browDown:.2,frown:.3};zo(p,'bz',{k:0,g:.8});S.play('hb',{g:.9});await sleep(1.3);S.play('hb',{g:1});
        const I=F.inf.map(fig).filter(Boolean);for(const q of I){q.dead=1;q.twitch=3;q.fcS=9;q.face={jaw:.75,browDown:.9,sneer:.8,upUp:.7,lowDown:.7,wide:.4};if(q.gt==null)q.play('z_angry',.25,1.4)}zo(p,'rz',{k:0,g:1.2});W.shake=.7;buzz([90,50,160]);let t=0;await until(dt=>{t+=dt;for(const q of I)q.inf.uTurn.value=cl(t/.7,0,1);return t>1.05});
        S.play('snap');$('fade').classList.add('on');await sleep(.45);for(const q of[...grup,me])if(!I.includes(q))q.root.visible=false;for(const q of I){q.play('z_idle',.1);q.face={jaw:.3,browDown:.6,sneer:.4,lowDown:.3}}W.hallT=.9;W.zoom=.25;S.play('hu2',{k:1,g:.8})}}
    else if(F.k=='pas'){ // trokasin prapa grupit; në fund të korridorit rrinë ata që i le jashtë
      const v=[[-.05,-2.1],[-.62,-3.0],[.60,-2.7]];PJ.forEach((p,i)=>{p.root.position.set(v[i][0],0,v[i][1]);p.root.rotation.y=Math.PI;p.root.traverse(o=>o.layers.set(2));p.setEnv(null,1);p.look=null;p.play('z_idle',0,rnd(.7,.95));p.tilt=rnd(.12,.24)*(i%2?1:-1);p.dead=1;p.inf.uTurn.value=1;L.dalin.add(p);p.root.visible=true});
      S.loop('dawn',.16,1.6);S.loop('dread',.30,1.4);for(let i=0;i<3;i++){S.play(['kn1','kn2','kn3'][i],{k:1,g:1.35});W.shake=.16;await sleep(.4)}
      for(const q of[...grup,me]){q.face={browUp:.8,wide:.5,frown:.45,jaw:.06}}W.pitch=-.17;W.zoom=1;W.flick=.35;W.calm=0;await sleep(1.1);zo(null,'gz',{g:.9});for(const p of PJ)L.walk(p,p.root.position.x*.8,p.root.position.z-1.6,'z_walk',.8).then(()=>p.play('z_idle',.4)).catch(()=>{});await sleep(.9);zo(null,'rz',{g:1});await sleep(1.4)}
    else if(F.k=='falje'){const p=fig(F.fal[0]);if(p){S.pre(p.e.id,2);await sleep(.3);ofro(p,.6,1.3).catch(()=>{});p.known=1;p.look=null;p.face={smile:.9,browUp:.35,squint:.2};await talk(p,'fm',{gap:.7});W.zoom=0}}
    else if(F.k=='krejt'||F.k=='shkallet'){if(F.k=='krejt'){W.hallT=2.1;let t=0;until(dt=>{t+=dt;W.dawnT=.16*cl(t/1.8,0,1);return t>1.8}).catch(()=>{})}await thuaj('fd1',1)}
    else if(F.k=='vetem'){me.face={frown:.35,browUp:.3};S.loop('dawn',.22,2);await sleep(1.2);me.look=V(.9,1.2,-3);await sleep(1.6)}
    else await sleep(.9);
    hud.hidden=true;hud.classList.remove('fund')}
  // ---------- humbja: lojtari është për tokë dhe ai që e zuri rri mbi të. Kthen pamjen, që të llogaritet prapë kur kthehet telefoni
  function rrezik(p,k){const ul=Z[p.e.id]?.low,z=k=='korridori'?-3.4:1.12,P=p.root.position,hd=V();P.set(0,0,z-(ul?1.72:1.95));p.root.rotation.y=0;p.root.visible=true;p.look=null;p.lookW=.95;p.play(ul?'z_crawl':'z_idle',0,ul?.14:1);W.hallT=k=='terri'?.12:.85;W.powerT=k=='terri'?0:k=='dera'?.12:.4;W.redT=k=='terri'?.22:k=='dera'?.6:.12;W.flick=.2;W.torchOn=1;W.tI=ul?24:42;
    return()=>{const q=innerWidth/innerHeight,h=Math.tan(W.fov*Math.PI/360),C=W.pos;C.set(0,ul?.24:.40,z);p.update(.016,W.c.position);p.root.updateMatrixWorld(true);p.b.Head.getWorldPosition(hd);const y=q<1?0:Math.atan(.40*h*q);W.yaw=W.yawS=y;W.tx=Math.tan(y);W.pitch=W.pitS=Math.atan2(hd.y+.06-C.y,C.z-hd.z)-Math.atan((ul?.34:q<1?.66:.60)*h)}}
  // ---------- ekrani i fundit: a është fund i ri, çka u fitua, rezultati i ditës
  function mbaro(win,k,o){const G=L.G;R.length=0;const iRi=fundi(k),nF=Object.keys(FUND).filter(x=>fundet()[x]).length;
    if(win){if(!G.lost&&o.n)shto('jashte');if(G.hp>90)shto('dera90');if(o.n>=NP)shto('krejt');if(o.A.length>2)shto('shkallet');if(G.ve=='nata')shto('nata')}if(nF>7)shto('fundet');
    let m=null;if(G.dita){m={d:G.dita,w:win?1:0,n:o.n,hp:Math.round(G.hp),k:G.floor,h:(G.h+(win?'':'0')).slice(0,N0)};const q=G.ditaM=ruajDiten(m);if(q.rr>2)shto('dite');$('edt').replaceChildren(katroret(m.h),...(q.h!=m.h||q.n!=m.n?[el('p','mut','Numërohet loja e parë e sotme: '+siShkoi(q)+'.')]:[]))}
    $('edt').hidden=!m;$('end').scrollTop=0;$('ef').textContent=(iRi?'Fund i ri. ':'')+'Ke parë '+nF+' nga '+Object.keys(FUND).length+' funde.';const f=G.fit||[];$('esh').hidden=!f.length;$('esh').textContent=(f.length>1?'Shenja të reja: ':'Shenjë e re: ')+f.map(k=>SHENJA[k][0]).join(', ')+'.';$('dsh').hidden=!m;$('new').hidden=!!m}
  // ---------- lista e shenjave dhe e fundeve
  function lista(){const a=fitimet(),f=fundet(),K=Object.keys(SHENJA),F=Object.keys(FUND),li=(t,d,po)=>{const e=el('li',po?'po':'');e.append(el('b','',t),el('span','',d));return e};
    $('sh1').textContent='Shenjat: '+K.filter(k=>a[k]).length+' nga '+K.length;$('shl').replaceChildren(...K.map(k=>li(SHENJA[k][0],SHENJA[k][1],a[k])));$('sh2').textContent='Fundet: '+F.filter(k=>f[k]).length+' nga '+F.length;$('fnl').replaceChildren(...F.map(k=>li(f[k]?FUND[k][0]:'Ende pa u parë',FUND[k][1],f[k])));$('shd').showModal();$('shd').scrollTop=0}
  // ---------- loja e ditës
  async function dergo(b,q){if(!q)return;const t=rezultati(q,FAQJA),T0=b.textContent;
    if(navigator.share&&matchMedia('(pointer:coarse)').matches)try{await navigator.share({text:t});return}catch(x){if(x.name=='AbortError')return}
    try{await navigator.clipboard.writeText(t);b.textContent='U kopjua';setTimeout(()=>b.textContent=T0,2400)}catch{hapDiten();$('dtk').hidden=$('dtm').hidden=true;const a=$('dtx');a.value=t;a.hidden=false;a.focus();a.select()}}
  function hapDiten(){const q=dita();$('dtt').textContent=q?data(q.d,1)[0].toUpperCase()+data(q.d,1).slice(1):'Loja e ditës';$('dtx').hidden=true;
    $('dtp').textContent=q?siShkoi(q)+'.':'Sot krejt lojtarët i kanë të njëjtit njerëz dhe të njëjtat kate. Numërohet vetëm loja e parë dhe nuk ruhet në mes.';$('dtk').replaceChildren(...(q?[katroret(q.h)]:[]));$('dtk').hidden=!q;$('dtm').hidden=!q;$('dtm').textContent='Loja e re vjen nesër.'+(q&&q.rr>1?' Ke luajtur '+q.rr+' ditë rresht.':'');
    $('dts').hidden=!q;$('dtn').textContent=q?'Luaje prapë, pa rezultat':'Nise';$('dtn').className=q?'lnk':'lnk go';if(!$('dtd').open)$('dtd').showModal()}
  $('shb').onclick=lista;$('shx').onclick=()=>$('shd').close();$('dit').onclick=hapDiten;$('dtc').onclick=()=>$('dtd').close();$('dts').onclick=e=>dergo(e.currentTarget,dita());$('dsh').onclick=e=>dergo(e.currentTarget,L.G.ditaM);$('dtn').onclick=()=>{$('dtd').close();L.nisDiten(sot())};
  return{fitorja,skena,rrezik,mbaro,lista,hapDiten,
    // shenja e re gjatë lojës: shfaqet sapo lifti të niset, që të mos e pengojë vendimin
    arrit(k){if(!L.G.test&&shto(k))R.push(k)},
    tik(dt){if(td>0){if((td-=dt)<=0)B.classList.remove('on')}else if(R.length&&W.ride&&!$('hud').hidden&&$('acts').hidden&&$('zgj').hidden&&$('krt').hidden){$('shn').textContent=SHENJA[R.shift()][0];B.classList.add('on');td=4;S.play('ding',{g:.3,r:1.5})}},
    pastro(){R.length=0;td=0;B.classList.remove('on');$('hud').classList.remove('fund')},
    meny(){const q=dita();$('ditn').textContent=q?(q.w?q.n+' nga '+NP:'Kati '+q.k):data(sot(),1);$('dit').disabled=false}}}
