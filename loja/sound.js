// Të gjithë tingujt krijohen në telefon, pa skedarë audio
{
let c,m,nb,hum,on=true;const R=Math.random;
function init(){if(c){c.resume();return}const A=window.AudioContext||window.webkitAudioContext;if(!A)return;c=new A();m=c.createGain();m.gain.value=on?.9:0;const q=c.createDynamicsCompressor();m.connect(q);q.connect(c.destination);
  nb=c.createBuffer(1,c.sampleRate*2,c.sampleRate);const d=nb.getChannelData(0);for(let i=0;i<d.length;i++)d[i]=R()*2-1;
  hum=c.createGain();hum.gain.value=0;hum.connect(m);for(const f of[41,55,82.7]){const o=c.createOscillator();o.type='sawtooth';o.frequency.value=f;const l=c.createBiquadFilter();l.type='lowpass';l.frequency.value=130;o.connect(l);l.connect(hum);o.start()}
  const a=c.createBufferSource();a.buffer=nb;a.loop=true;const l=c.createBiquadFilter();l.type='lowpass';l.frequency.value=170;const g=c.createGain();g.gain.value=.09;a.connect(l);l.connect(g);g.connect(m);a.start()}
function env(g,t,a,v,d){g.gain.setValueAtTime(.0001,t);g.gain.exponentialRampToValueAtTime(v,t+a);g.gain.exponentialRampToValueAtTime(.0001,t+a+d)}
function noise(v,d,f,ty='lowpass',q=1,at=0,f2){if(!c)return;const t=c.currentTime+at,s=c.createBufferSource();s.buffer=nb;s.loop=true;const b=c.createBiquadFilter();b.type=ty;b.frequency.setValueAtTime(f,t);if(f2)b.frequency.exponentialRampToValueAtTime(f2,t+d);b.Q.value=q;const g=c.createGain();env(g,t,.006,v,d);s.connect(b);b.connect(g);g.connect(m);s.start(t,R());s.stop(t+d+.1)}
function tone(f,v,d,ty='sine',at=0,f2,a=.008){if(!c)return;const t=c.currentTime+at,o=c.createOscillator();o.type=ty;o.frequency.setValueAtTime(f,t);if(f2)o.frequency.exponentialRampToValueAtTime(f2,t+d);const g=c.createGain();env(g,t,a,v,d);o.connect(g);g.connect(m);o.start(t);o.stop(t+d+a+.1)}
function growl(v=.5,d=1.2,p=1){if(!c)return;const t=c.currentTime,o=c.createOscillator(),l=c.createOscillator(),lg=c.createGain(),g=c.createGain(),w=c.createWaveShaper(),b=c.createBiquadFilter();const k=new Float32Array(256);for(let i=0;i<256;i++)k[i]=Math.tanh((i/128-1)*7);w.curve=k;
  o.type='sawtooth';o.frequency.setValueAtTime(70*p,t);o.frequency.linearRampToValueAtTime(118*p,t+d*.4);o.frequency.linearRampToValueAtTime(48*p,t+d);l.frequency.value=27;lg.gain.value=34*p;l.connect(lg);lg.connect(o.frequency);b.type='bandpass';b.frequency.setValueAtTime(420*p,t);b.frequency.linearRampToValueAtTime(900*p,t+d*.4);b.frequency.linearRampToValueAtTime(260*p,t+d);b.Q.value=1.3;env(g,t,.06,v,d);o.connect(w);w.connect(b);b.connect(g);g.connect(m);o.start(t);l.start(t);o.stop(t+d+.2);l.stop(t+d+.2);noise(v*.35,d*.8,700*p,'bandpass',.8)}
window.Snd={init,growl,mute(){on=!on;if(m)m.gain.value=on?.9:0;return on},hum(v){if(c)hum.gain.setTargetAtTime(v,c.currentTime,.4)},
  ding(){tone(880,.22,1.5);tone(1318,.1,1.2);tone(698,.18,1.8,'sine',.32)},door(){noise(.22,.85,900,'bandpass',.7,0,300);tone(66,.2,.8,'sawtooth',0,48);noise(.35,.12,240,'lowpass',1,.82)},
  bang(p=1){noise(1.1*p,.35,330,'lowpass',1.5);tone(74,1*p,.5,'sine',0,32);tone(311,.16*p,.9,'triangle',0,290);tone(467,.1*p,.7,'square',0,440);noise(.35*p,.25,2600,'bandpass',4)},
  step(v=.12){noise(v,.09,300+R()*140)},tick(){tone(1500,.06,.05,'square')},good(){tone(210,.3,.16,'square',0,140);noise(.35,.12,1200)},scrape(){noise(.2,.9,2900,'bandpass',14,0,1700);noise(.16,.8,4100,'bandpass',18,.1,2500)},
  scream(){growl(1.1,1.8,2.3);for(const f of[720,905,1260])tone(f,.22,1.5,'sawtooth',0,f*.55,.02);noise(.7,1.3,2200,'bandpass',.8)},far(){tone(620,.05,1.3,'sawtooth',0,300,.1);noise(.06,1.2,1200,'bandpass',2)},
  heart(){tone(58,.6,.16,'sine',0,40);tone(52,.42,.18,'sine',.2,36)},snap(){noise(.9,.4,5200,'highpass',1);tone(120,.3,.2,'square',0,40)},talk(p){for(let i=0;i<5;i++)tone(p*(1+R()*.25),.035,.08,'triangle',i*.11,p*.85)},
  dead(){tone(43,.9,2.6,'sawtooth',0,26,.02);noise(.6,1.8,220)},dawn(){[261,329,392,523].forEach((f,i)=>tone(f,.13,3.5,'sine',i*.35,f,.4))}};
}
