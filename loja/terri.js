// Ikja e rrymës: kati është krejt i errët. Nga larg nuk shihet kush vjen, vetëm dëgjohet: njeriu thërret, zombi rrënkon.
// Drita e dorës arrin pak metra, harxhon baterinë dhe i nxit zombitë; mund të fiket.
import {Z} from './rregulla.js';
const $=i=>document.getElementById(i);
export function terri(L){
  const{W,S,sleep,until,talk,tip,zo,rnd,V,ka,buzz,btn}=L,b=$('dl');let on=0,n=0,ndez=0,arb=0;
  const teksti=()=>{b.hidden=!on;b.textContent=W.torchOn?'Fike dritën':'Ndize dritën'};
  const pyetja=()=>S.line('ti','dr2')?.t||'Kush është aty?';
  const TR={
    get on(){return on},
    // sa sekonda ka qenë ndezur drita në këtë kat
    get ndez(){return arb?99:ndez},
    drita(v){if(!on)return;W.torchOn=(v??!W.torchOn)?1:0;S.play('click',{g:.6});teksti()},
    hap(dt){if(on&&W.torchOn)ndez+=dt},
    // rryma ndalet sapo të ndalet lifti
    async ndalet(r){
      const k=++n,G=L.G;W.flick=.75;S.var('fl',2,{g:1});await sleep(.55);on=1;ndez=arb=0;W.flick=0;W.powerT=0;W.hallT=0;W.terr=1;W.torchOn=0;teksti();S.play('snap',{g:1});S.loop('buzz',0,.1);S.loop('boil',0,.3);S.loop('room',.05,.6);S.loop('dread',.10,2);W.redT=.30;W.shake=.35;buzz(45);
      await sleep(.75);W.torchOn=1;S.play('click',{g:.6});teksti();await talk(null,'dr1',{gap:.1});
      if(ka('hamiti')){const q=L.ins.find(p=>p.e.id=='hamiti');S.play('click',{g:.4});W.zj={p:q?V(q.root.position.x*.78,1.22,.22):V(-.42,1.25,.15),k:0};until(dt=>{if(k!==n||!on||!W.zj)return 1;W.zj.k=Math.min(15,W.zj.k+dt*20)}).catch(()=>{});if(!G.kshQ){G.kshQ=1;tip('Qinani e ndezi shkrepsën.',3)}}
      else if(!G.kshT){G.kshT=1;tip('Dëgjo kush po vjen. Drita i nxit zombitë dhe harxhon baterinë.',6)}
      if(ka('arberi'))sleep(rnd(5,7)).then(()=>{if(k===n&&on){arb=1;TR.kthe('Arbëri e ktheu rrymën.')}}).catch(()=>{})},
    // rryma kthehet: vetë kur mbyllet dera, ose nga Arbëri
    kthe(t){if(!on)return;on=0;n++;W.terr=0;W.zj=null;W.powerT=1;W.hallT=1;W.redT=0;W.flick=.05;W.torchOn=1;teksti();S.var('fl',2,{g:.7});S.loop('buzz',.05);S.loop('room',.16);S.loop('dread',0,1.5);if(t)tip(t,3.5)},
    pastro(){on=0;n++;W.terr=0;teksti()},
    // njeriu nga larg: thërret vetë, ose përgjigjet kur e pyet; i infektuari hesht dhe rrënkon ulët. fund(): lojtari vendosi ose loja u ndal
    larg(p,e,fund){const inf=p.inft,lie=inf&&e.gj;let py=0,tha=0;
      const fol=async k=>{tha=1;if(inf&&!lie)zo(p,'bz',{g:.8});await talk(p,k,{g:.85})};
      $('ask').textContent=pyetja();$('ask').disabled=false;
      const vet=(async()=>{await sleep(rnd(2.4,3.6));if(tha||py||fund())return;if(inf&&!lie){zo(p,'bz',{g:.9});return}await fol('hi')})();vet.catch(()=>{});
      return{get tha(){return tha},pyet:async()=>{if(py||fund())return;py=1;$('ask').disabled=true;try{S.cut(e.id);await talk(null,'dr2',{gap:.15});if(fund())return;p.known=inf&&!lie?0:1;await fol(inf&&!lie?'zwho':'who')}catch{}}}},
    // zombi në terr: së pari vetëm hapat, pastaj fryma, pastaj rrënkimet; sulmon më shpejt kur e sheh dritën ose kur e thërret
    async zombi(p,e,r){
      const q=Z[e.id],P=p.root.position,cp=p.clip(q.low?'z_crawl':'z_walk'),wv=cp.v*(p.leg*100/cp.leg),v=q.low?.85:.72;let c=null,py=0,t=0,sd=0,nz=rnd(1.5,2.2),ng=0,k=0;const T=rnd(5.2,7.6);
      P.set(rnd(-.3,.3),0,-9.8);p.root.rotation.y=0;p.root.visible=true;p.look=null;p.lookW=.8;p.play(q.low?'z_crawl':'z_walk',0,v/wv);p.root.updateMatrixWorld();await L.doors(0,1.1);
      const act=L.act;act.shut=()=>c='shut';act.let=()=>{};act.ask=async()=>{if(py||c)return;py=1;$('ask').disabled=true;ng+=.35;await talk(null,'dr2',{gap:.1}).catch(()=>{});if(!c)zo(p,'gz',{g:1.35})};
      $('ask').textContent=pyetja();$('ask').disabled=false;$('let').disabled=true;btn(['ask','let','shut']);
      await until(dt=>{t+=dt;ng+=dt*(W.torchOn?1:.55)/T;P.z+=v*dt;P.x*=1-dt*.2;sd+=v*dt;if(sd>.52){sd=0;L.step(p,.9)}
        if((nz-=dt)<0){nz=k++?rnd(.9,1.7):rnd(.8,1.2);zo(p,k==1?'bz':['gz','gz','bz','hz'],{g:k==1?1:1.15})}
        return c||ng>=1||P.z>-2.7});
      S.loop('dread',.30,1);if(!c)zo(p,'rz',{g:1.2});await L.assault(p,q.v,q.hits,q.n,!c,!!c);S.loop('dread',0,2)}
  };
  b.onclick=()=>TR.drita();
  return TR}
