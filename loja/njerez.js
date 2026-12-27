// Fleta e njerëzve në lift: kush është brenda, çka di të bëjë secili, dhe kush zbret kur lifti është plot
import {H,KUSH,AF} from './rregulla.js';
import {U} from './human.js';
const $=i=>document.getElementById(i),RE=Object.keys(H),el=(n,k,t)=>{const e=document.createElement(n);if(k)e.className=k;if(t!=null)e.textContent=t;return e};
// fotografia e fytyrave merret qysh në nisje, që lista të mos hapet me katrorë të zinj
let FT;export const merrFytyrat=()=>{if(FT)return;FT=new Image();FT.onerror=()=>{FT=null};FT.src=U('t/fyt.webp')};
// fytyra e secilit, nga një fotografi e përbashkët me 6x4 fytyra; i mban përmasat e veta sado e gjatë që është kartela
export const fytyra=id=>{const i=RE.indexOf(id),e=el('i','ft'),f=el('i');f.style.backgroundImage=`url("${U('t/fyt.webp')}")`;f.style.backgroundPosition=`${i%6*20}% ${(i/6|0)*100/3}%`;e.append(f);return e};
export const kartela=(id,rr=[])=>{const s=el('span');s.append(el('b','',H[id][0]),el('em','',KUSH[id]),el('span','',AF[id][1]));for(const[k,t]of rr)s.append(el('span',k,t));return[fytyra(id),s]};
// L: [{id, rr:[[ngjyra, rreshti]]}]; o: t titulli, p teksti, n sa veta zgjidhen, bt butonat [{k, t(zgjedhja), po(zgjedhja), kq}], x butoni i kthimit. Kthen {k, z:[kush]} ose null
export function fleta(L,o){return new Promise(ok=>{const d=$('njz'),l=$('njl'),b=$('njb'),n=o.n||1;let z=[],kt=null;$('njt').textContent=o.t;$('njp').textContent=o.p||'';$('njp').hidden=!o.p;
  const bt=(o.bt||[]).map(q=>{const e=el('button','lnk '+(q.kq||''));e.dataset.k=q.k;e.onclick=()=>{kt={k:q.k,z};d.close()};e.fresko=()=>{e.textContent=q.t(z);e.disabled=!q.po(z)};return e}),fresko=()=>{for(const c of l.children)c.setAttribute('aria-pressed',z.includes(c.dataset.id));bt.forEach(e=>e.fresko())};
  l.replaceChildren(...L.map(q=>{const c=el('button','nj');c.dataset.id=q.id;c.append(...kartela(q.id,q.rr));c.disabled=!!q.jo;c.onclick=()=>{z=z.includes(q.id)?z.filter(x=>x!=q.id):[...z,q.id].slice(-n);fresko()};return c}));
  const x=el('button','lnk',o.x||'Mbylle');x.dataset.k='x';x.onclick=()=>d.close();b.replaceChildren(...bt,x);b.classList.toggle('dy3',bt.length>1);fresko();d.onclose=()=>{d.onclose=null;l.replaceChildren();ok(kt)};if(!d.open)d.showModal();l.scrollTop=0})}
