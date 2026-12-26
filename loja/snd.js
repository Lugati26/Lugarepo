// Tingujt: incizime të vërteta + zërat shqip
import {marr as mer} from './human.js';
const rnd=(a,b)=>a+Math.random()*(b-a),pick=a=>a[Math.random()*a.length|0];
const SI={celiku:'roja'},si=id=>SI[id]||id; // Çeliku flet me zërin e rojës të kaluar nëpër tub metali
export class Sound{
  constructor(){this.on=true;this.vo={};this.tk={};this.L={};this.V={};this.vb={};this.merr()}
  // fjalët dhe tingujt; po dështoi, thirrja tjetër e provon nga e para
  merr(){if(this.fetching)return this.fetching;const f=this.fetching=(async()=>{[this.fx,this.vj,this.wj]=await Promise.all(['a/fx.json','a/v.json','a/w.json'].map(u=>mer(u,'json')));this.raw={fx:mer('a/fx.mp3','arrayBuffer',5),lp:mer('a/lp.mp3','arrayBuffer',5)};for(const k in this.raw)this.raw[k].catch(()=>{})})();f.catch(()=>{if(this.fetching===f)this.fetching=null});return f}
  async init(){if(this.c){this.c.resume();return this.rdy||this.gati()}try{if(navigator.audioSession)navigator.audioSession.type='playback'}catch(e){}const A=window.AudioContext||window.webkitAudioContext,c=this.c=new A({latencyHint:'interactive'});c.resume();
    const g=v=>{const n=c.createGain();n.gain.value=v;return n};this.master=g(this.on?1:0);const cp=c.createDynamicsCompressor();cp.threshold.value=-14;cp.ratio.value=5;cp.attack.value=.003;cp.release.value=.2;
    // kufizuesi i fundit: shumë tinguj njëherësh nuk guxojnë të krisin në telefon
    const lm=c.createDynamicsCompressor();lm.threshold.value=-7;lm.knee.value=0;lm.ratio.value=20;lm.attack.value=.001;lm.release.value=.09;this.out=g(1.1);this.master.connect(cp).connect(lm).connect(this.out).connect(c.destination);
    const ir=(t,lo)=>{const n=c.sampleRate*t|0,b=c.createBuffer(2,n,c.sampleRate);for(let k=0;k<2;k++){const d=b.getChannelData(k);let y=0;for(let i=0;i<n;i++){y+=((Math.random()*2-1)*Math.exp(-i/c.sampleRate*6.9/t)-y)*lo;d[i]=y}}const v=c.createConvolver();v.buffer=b;return v};
    this.rvK=ir(2.2,.35);this.rvC=ir(.35,.7);const rk=g(.55),rc=g(.35);this.rvK.connect(rk);this.rvC.connect(rc);
    // korridori dëgjohet i mbytur kur dera është mbyllur
    this.kor=g(1);this.lp=c.createBiquadFilter();this.lp.type='lowpass';this.lp.frequency.value=16000;this.kor.connect(this.lp);rk.connect(this.lp);this.kor.connect(this.rvK);this.lp.connect(this.master);this.cab=g(1);this.cab.connect(this.master);this.cab.connect(this.rvC);rc.connect(this.master);this.am=g(1);this.am.connect(this.master);
    return this.gati()}
  // zbërthimi i tingujve; efektet dhe sfondi veç e veç, që njëri të mos e pengojë tjetrin
  gati(){const c=this.c,r=this.rdy=(async()=>{await this.merr();const d=async k=>c.decodeAudioData((await this.raw[k]).slice(0));await Promise.all([d('fx').then(b=>{this.B=b;this.zombat()}),d('lp').then(b=>{this.P=b;for(const n of Object.keys(this.want||{}))this.loop(n,...this.want[n])})])})();r.catch(()=>{if(this.rdy===r)this.rdy=null;if(!this.B||!this.P)this.fetching=null});r.then(()=>this.raw={},()=>{});return r}
  muffle(k){if(!this.c||k===this.mk)return;this.mk=k;const t=this.c.currentTime;this.lp.frequency.setTargetAtTime(400*Math.pow(38,1-k),t,.08);this.kor.gain.setTargetAtTime(1-.45*k,t,.08)}
  // o: g forca, r shpejtësia, p majtas/djathtas, k 1=korridor
  play(n,o={}){if(!this.B)return 0;if(Array.isArray(n))n=pick(n);const e=this.fx.fx[n];return e?this.luaj(this.B,e,o):0}
  luaj(B,e,o){const c=this.c,s=c.createBufferSource(),g=c.createGain(),r=o.r||1;s.buffer=B;s.playbackRate.value=r;g.gain.value=o.g??1;let q=g;if(o.p){const p=c.createStereoPanner?.();if(p){p.pan.value=o.p;g.connect(p);q=p}}s.connect(g);q.connect(o.k?this.kor:this.cab);s.start(c.currentTime+(o.d||0),e[0],e[1]+.03);return e[1]/r}
  var(b,n,o){return this.play(b+(1+Math.random()*n|0),o)}
  // zombitë: 228 tinguj në tri skedarë që vijnë njëri pas tjetrit pa e vonuar nisjen
  async zombat(){if(this.zb)return;this.zb=[];this.zu={};this.zh=[];const c=this.c;for(let i=0;i<(this.fx.zn||0);i++)for(let k=0;k<3;k++)try{const b=await mer('a/z'+i+'.mp3','arrayBuffer',1);let B;try{B=await new OfflineAudioContext(1,1,32000).decodeAudioData(b.slice(0))}catch{B=await c.decodeAudioData(b)}this.zb[i]=B;break}catch{await new Promise(q=>setTimeout(q,1500))}}
  // k: gz rrënkim, rz ulërimë, hz goditje me zë, kz kafshim, bz frymë, dz derë, sz thonj, mz mish. Asnjë s'përsëritet pa kaluar dy të tretat e të tjerëve, as dy nga i njëjti burim afër njëri-tjetrit
  zo(k,o={}){if(!this.B)return 0;const L=this.fx.zx?.[k],A=[];if(L)for(let i=0;i<L.length;i++)if(this.zb?.[L[i][0]])A.push(i);if(!A.length){const f={gz:['gr',7],rz:['ro',3],hz:['gr',7],bz:['br',3],dz:['bang',5],sz:['scr',4],mz:['me',3]}[k];return f?this.var(f[0],f[1],o):this.play(['sc_a','sc_b'],o)}
    const n=this.zu[k]=(this.zu[k]||0)+1,C=A.filter(i=>!(n-this.zu[k+i]<=A.length*.66)),D=C.filter(i=>!this.zh.includes(L[i][3])),i=pick(D.length?D:C),e=L[i];this.zu[k+i]=n;this.zh.push(e[3]);if(this.zh.length>9)this.zh.shift();this.zf=k+(i+1);return this.luaj(this.zb[e[0]],[e[1],e[2]],{...o,g:(o.g??1)*1.25})}
  loop(n,v,t=.5,r=1){(this.want??={})[n]=[v,t,r];if(!this.P)return;const c=this.c;let L=this.L[n];if(!L){if(!v)return;const e=this.fx.lp[n],s=c.createBufferSource(),g=c.createGain();s.buffer=this.P;s.loop=true;s.loopStart=e[0];s.loopEnd=e[0]+e[1];g.gain.value=0;s.connect(g).connect(this.am);s.start(0,e[0]+Math.random()*e[1]*.8);L=this.L[n]={s,g}}L.g.gain.setTargetAtTime(v,c.currentTime,t/3);L.s.playbackRate.setTargetAtTime(r,c.currentTime,t/3)}
  hush(){this.cut();for(const n in this.want||{})this.loop(n,0,.4)}
  // w: skedari i dytë i zërit, me pyetjet dhe përgjigjet e shtuara
  pre(id,w){id=si(id);const n=(w?'w_':'v_')+id;return this.vb[n]||(this.vb[n]=mer('a/'+n+'.mp3','arrayBuffer',2).then(b=>this.c?this.c.decodeAudioData(b):b).catch(()=>{delete this.vb[n];return null}))}
  // zëri i dikujt para se të hapet dera; dera nuk pret më shumë se 12 sekonda
  gatit(id){return Promise.race([this.pre(id),new Promise(o=>setTimeout(o,12e3,null))])}
  line(id,k){id=si(id);const a=this.vj?.[id]?.[k],e=a||this.wj?.[id]?.[k];return e?{o:e[0],d:e[1],v:e[2],t:e[3],s:e[4],a:e[5],w:!a}:null}
  // e ndal zërin e dikujt (ose të krejtve) butë, pa krismë
  cut(id){if(!id)this.rg?.ndal();for(const k of id?[id]:Object.keys({...this.vo,...this.tk})){this.tk[k]=(this.tk[k]||0)+1;const v=this.vo[k];delete this.vo[k];if(v&&this.c)try{const t=this.c.currentTime;v.g.gain.setTargetAtTime(0,t,.03);v.s.stop(t+.16)}catch{}}}
  // flet: kthen rreshtin me kohët e buzëve; i njëjti njeri s'flet dy herë njëkohësisht
  async say(id,k,o={}){this.cut(id);const tk=this.tk[id];await this.merr();const l=this.line(id,k);if(!l)return null;let b=await Promise.race([this.pre(id,l.w),new Promise(o=>setTimeout(o,9000,null))]);/* zëri s'erdhi me kohë: mbeten titrat */if(b instanceof ArrayBuffer){b=this.c?await this.c.decodeAudioData(b.slice(0)).catch(()=>null):null;if(b)this.vb[(l.w?'w_':'v_')+si(id)]=Promise.resolve(b)}
    if(tk!==this.tk[id])return null;if(b&&this.c){const c=this.c,s=c.createBufferSource(),g=c.createGain();s.buffer=b;g.gain.value=o.g??1;let q=s;if(o.z){const f=c.createBiquadFilter();f.type='peaking';f.frequency.value=260;f.gain.value=5;s.connect(f);q=f}if(SI[id])q=this.tub(s);q.connect(g);g.connect(o.k?this.kor:this.cab);s.start(0,l.o,l.d+.06);this.vs=s;this.vo[id]={s,g};if(!window.__noraf){const t0=c.currentTime,lat=()=>Math.min(.25,(c.outputLatency||0)+(c.baseLatency||0));let ex=0,pt=performance.now();l.now=()=>{const n=performance.now();if(c.state!='running')ex+=Math.min(.1,(n-pt)/1e3);pt=n;return c.currentTime-t0-lat()+ex}}}return l}
  // zëri nga kazani: modulim i ulët dhe jehonë e shkurtër tubi
  tub(s){const c=this.c,m=c.createGain(),o=c.createOscillator(),og=c.createGain(),d=c.createDelay(.05),fb=c.createGain(),lp=c.createBiquadFilter(),x=c.createGain();m.gain.value=.75;o.frequency.value=43;og.gain.value=.35;d.delayTime.value=.0085;fb.gain.value=.55;lp.type='lowpass';lp.frequency.value=3200;x.gain.value=.95;o.connect(og).connect(m.gain);s.connect(m);m.connect(lp);m.connect(d);d.connect(fb).connect(d);d.connect(lp);lp.connect(x);o.start();s.addEventListener('ended',()=>{o.stop();setTimeout(()=>x.disconnect(),400)});return x}
  // çiftja: 0 e shtëna, 1 çekiçi që ngrihet
  krisje(k,o={}){if(!this.c)return;const c=this.c,t=c.currentTime,to=o.k?this.kor:this.cab,zh=(d,f,q,g,ty='bandpass',t0=t)=>{const n=c.sampleRate*d|0,b=c.createBuffer(1,n,c.sampleRate),x=b.getChannelData(0);for(let i=0;i<n;i++)x[i]=(Math.random()*2-1)*Math.exp(-i/n*6);const s=c.createBufferSource(),F=c.createBiquadFilter(),G=c.createGain();s.buffer=b;F.type=ty;F.frequency.value=f;F.Q.value=q;G.gain.value=g;s.connect(F).connect(G).connect(to);s.start(t0)};
    if(k){for(const a of[0,.13]){zh(.035,2600,3,.9,'bandpass',t+a);zh(.05,900,2,.5,'bandpass',t+a+.012)}return}
    zh(.09,1800,.4,1.5,'highpass');zh(.38,900,.4,2.2,'lowpass');zh(1.3,320,.3,1.1,'lowpass');const s=c.createOscillator(),G=c.createGain();s.frequency.setValueAtTime(130,t);s.frequency.exponentialRampToValueAtTime(34,t+.22);G.gain.setValueAtTime(1.6,t);G.gain.exponentialRampToValueAtTime(.001,t+.42);s.connect(G).connect(to);s.start(t);s.stop(t+.45)}
  // zilja e telefonit: dy tinguj që alternojnë shpejt + dridhja; në xhep dëgjohet e mbytur, hap() e nxjerr jashtë
  ring(){this.rg?.ndal();if(!this.c)return{hap(){},ndal(){}};const c=this.c,t0=c.currentTime+.05,o=c.createOscillator(),v=c.createOscillator(),a=c.createGain(),b=c.createGain(),f=c.createBiquadFilter(),g=c.createGain(),hp=c.createBiquadFilter();
    o.type='square';v.type='sawtooth';v.frequency.value=158;a.gain.value=b.gain.value=0;f.type='lowpass';f.frequency.value=950;f.Q.value=.6;hp.type='highpass';hp.frequency.value=120;g.gain.value=.55;
    for(let n=0;n<9;n++)for(const s of[0,.62]){const t=t0+n*2.1+s;for(let i=0;i<10;i++)o.frequency.setValueAtTime(i%2?1568:1245,t+i*.045);for(const[x,p]of[[a,.10],[b,.16]]){x.gain.setValueAtTime(0,t);x.gain.linearRampToValueAtTime(p,t+.012);x.gain.setValueAtTime(p,t+.41);x.gain.linearRampToValueAtTime(0,t+.45)}}
    o.connect(a);v.connect(b);a.connect(f);b.connect(f);f.connect(hp).connect(g).connect(this.cab);o.start(t0);v.start(t0);o.stop(t0+20);v.stop(t0+20);let h=0,z=0;
    return this.rg={hap:()=>{if(h)return;h=1;f.frequency.setTargetAtTime(5200,c.currentTime,.12);g.gain.setTargetAtTime(.8,c.currentTime,.12)},ndal:()=>{if(z)return;z=1;this.rg=null;g.gain.setTargetAtTime(0,c.currentTime,.015);o.stop(c.currentTime+.12);v.stop(c.currentTime+.12)}}}
  // zëri që nisi në korridor kalon në lift bashkë me personin, që të mos mbytet kur mbyllet dera
  brenda(id){const v=this.vo[id];if(v&&this.c)try{v.g.disconnect();v.g.connect(this.cab)}catch{}}
  drop(id){id=si(id);delete this.vb['v_'+id];delete this.vb['w_'+id]}
  mute(){this.on=!this.on;if(this.master)this.master.gain.setTargetAtTime(this.on?1:0,this.c.currentTime,.03);return this.on}
}
