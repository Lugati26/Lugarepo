// Rregullat e lojës: personat, vështirësia, aftësitë, radha e kateve, gjasat nga shkallët, fundet, shenjat e fituara, loja e ditës. Këtu s'ka grafikë.
export const H={puntori:['Besimi'],biznesi:['Arditi'],plaku:['Xha Rexhepi'],plaka:['Nana Hyrë',1],studenti:['Liridoni'],vrapuesja:['Vesa',1],gruaja:['Drita',1],roja:['Agroni'],infermierja:['Sara',1],shefi:['Fatmiri'],mjeku:['Dr. Iliri'],vajza:['Mira',1],blerimi:['Blerimi'],teuta:['Teuta',1],genci:['Genci'],valbona:['Valbona',1],faruku:['Faruku'],linda:['Linda',1],arberi:['Arbëri'],zekri:['Zekri'],strategi:['Strategi'],hamiti:['Qinan'],xhaviti:['Xhavit'],esati:['Esati'],cima:['Cima'],dreni:['Dreni']};
// kush është secili: shkruhet në kartelë dhe duhet mbajtur mend kur dikush flet prapa derës
export const KUSH={puntori:'Mirëmbajtësi i dyerve',biznesi:'Punon në zyrën 14',plaku:'Banon këtu dyzet vjet',plaka:'Banore, të gjithë i thonë nana',studenti:'Banon me shokët',vrapuesja:'Ishte në palestër',gruaja:'Nga banesa 7',roja:'Roja, këtu prej tre vjetësh',infermierja:'Infermiere në klinikë',shefi:'Ka furrë buke',mjeku:'Mjek, erdhi për një vizitë',vajza:'Studente',blerimi:'Taksist',teuta:'Mësuese, banon në fund të korridorit',genci:'Avokat',valbona:'Punon në recepsion',faruku:'Dikur ushtar',linda:'Ishte në festë te një shoqe',arberi:'Elektricist',zekri:'Të gjithë e njohin',strategi:'Flet vazhdimisht në telefon',hamiti:'Erdhi me Xhavitin',xhaviti:'Erdhi me Qinanin',esati:'I iku një zombi me këmbë të lënduara',cima:'Erdhi me Drenin',dreni:'Erdhi me Cimën'};
// shenjat e infeksionit: zbehje, vena, kafshim, sy
export const SIGN={sy:[[.1,.1,0,1],'Sytë i kishte të zbardhur.','Sytë i ka të zbardhur'],vena:[[.25,1,0,.2],'Venat e zeza i dukeshin në qafë dhe në fytyrë.','Vena të zeza në fytyrë'],kafsh:[[.2,.25,1,.15],'Kishte një kafshim në qafë.','Kafshim në qafë'],lekura:[[1,.3,0,.2],'Lëkura ishte e hirtë, si e vdekur.','Lëkura e hirtë']};
export const Z={z1:{d:5,n:'Vrapuesi',c:'z_run',r:.66,v:3.7,hits:2,idle:'z_hunch'},z2:{d:4,n:'Zvarranikja',c:'z_crawl',r:3.1,v:2.1,hits:2,low:1,f:1},z3:{d:6,n:'Kasapi',c:'z_walk',r:2.1,v:1.75,hits:3,idle:'z_angry',big:1},z4:{d:5,n:'E zeza e katit',c:'z_run',r:.6,v:3.3,hits:2,idle:'z_creep',f:1},z5:{d:5,n:'Lugati',m:'z3',c:'z_run',r:.82,v:4.6,hits:2,say:3.2},z6:{d:3,n:'Zombi i çalë',m:'z1',c:'z_drag',r:1.35,v:.56,hits:2,idle:'z_drag',vet:1},z7:{d:4,n:'Jehona',m:'z4',c:'z_run',r:.6,v:3.2,hits:2,idle:'z_creep',f:1,vet:1}};
export const MD=id=>Z[id]?.m||({zekri:'genci',hamiti:'puntori',xhaviti:'plaku',esati:'blerimi'}[id]||id),DYTI={z1:'z2',z2:'z1',z3:'z1',z4:'z2'},MS=e=>e.k=='D'?[MD(e.z),MD(DYTI[e.z])]:e.id=='xhaviti'?['plaku','puntori']:e.id=='esati'?['blerimi','z1']:e.id=='cima'?['cima','dreni']:e.s2==2?['strategi','femija1','femija2']:[MD(e.id)];
// VEQ: secili ka skenën ose kohën e vet; VET: një skedar zëri, pa pyetje
export const VEQ=['zekri','strategi','puntori','xhaviti','esati','cima'],ME_TJETRIN=['hamiti','dreni'],VET=new Set(['strategi','xhaviti','esati','cima']),N0=24,NP=14;
// sa kate për çdo lloj: H njeri i shëndoshë (dy herë vijnë dy bashkë), F e fsheh kafshimin, M i infektuar, B zombi, D dalje në korridor, J zë prapa derës; dr: kate pa rrymë
export const NQ={H:10,F:2,M:4,B:4,D:2,J:2,dr:2};
export const KRAHET={hamiti:'xhaviti',xhaviti:'hamiti',cima:'dreni',dreni:'cima'};

// ---------- rastësia: e zakonshme, ose e njëjtë për krejt lojtarët (loja e ditës)
export const fara=s=>{let h=1779033703^s.length;for(let i=0;i<s.length;i++){h=Math.imul(h^s.charCodeAt(i),3432918353);h=h<<13|h>>>19}h=Math.imul(h^h>>>16,2246822507);h=Math.imul(h^h>>>13,3266489909);h^=h>>>16;return()=>{h=h+0x6D2B79F5|0;let t=Math.imul(h^h>>>15,1|h);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296}};
export const perziej=(a,R=Math.random)=>{a=[...a];for(let i=a.length-1;i>0;i--){const j=R()*(i+1)|0;[a[i],a[j]]=[a[j],a[i]]}return a};
const nje=(a,R)=>a[R()*a.length|0];

// ---------- vështirësia
// vend: sa veta nxë lifti; dem: dëmi i derës; koha: sa pret kush është te dera; shty: sa vlen një shtytje; pyet: sa pyetje; gj: sa shpesh gënjejnë; bat: sa shpejt harxhohet bateria; hap: sa shpejt ndryshon i kafshuari në lift
export const VE={lehte:{n:'Lehtë',t:'8 vende në lift, dera mban më shumë dhe ke më shumë kohë.',vend:8,dem:.72,koha:1.35,shty:1.25,pyet:5,gj:.25,bat:.7,hap:.75},
 normal:{n:'Normal',t:'6 vende në lift. Loja ruhet çdo 4 kate.',vend:6,dem:1,koha:1,shty:1,pyet:4,gj:.5,bat:1,hap:1},
 nata:{n:'Nata e fundit',t:'5 vende, dera mban pak dhe loja nuk ruhet. Një jetë e vetme.',vend:5,dem:1.22,koha:.82,shty:.92,pyet:3,gj:.7,bat:1.3,hap:1.25,pa:1}};

// ---------- aftësitë: [lloji, çka shkruan në kartelë]. Vlejnë sa kohë që personi është në lift
export const AF={puntori:['dera','E ndreq derën, pak edhe në çdo kat'],mjeku:['mjek','I gjen dhe i shëron të kafshuarit në lift'],roja:['forca','E mban derën fort: dëmtohet më pak'],faruku:['forca','E mban derën fort: dëmtohet më pak'],shefi:['shtyn','I fortë: dera kthehet më lehtë'],xhaviti:['shtyn','I fortë: dera kthehet më lehtë'],infermierja:['shenja','Të thotë ku ta drejtosh dritën dhe sjell një ndihmë të parë'],teuta:['genj','E kap kur dikush gënjen'],genci:['pyetje','Bën edhe dy pyetje më shumë'],valbona:['koha','I qetëson njerëzit: ke më shumë kohë te dera'],vajza:['degjo','Dëgjon a ka zombi në katin tjetër'],strategi:['degjo','Merr lajme me telefon: a ka zombi në katin tjetër'],gruaja:['zeri','E njeh zërin e rremë prapa derës'],plaku:['shkall','I njeh shkallët: ata që zbresin kanë më shumë gjasa'],blerimi:['shkall','Me taksi te shkallët: ata që zbresin kanë më shumë gjasa'],biznesi:['gjasa','I njehson gjasat e secilit nga shkallët'],plaka:['lutja','Një herë e ndal derën kur do të thyhej'],studenti:['bateri','Ka bateri rezervë: drita zgjat më shumë'],vrapuesja:['korridor','E shpejtë: 7 sekonda më shumë në korridor'],cima:['koha','Me fjalë i mban njerëzit: ke më shumë kohë te dera'],dreni:['degjo','Hesht dhe dëgjon a ka zombi në katin tjetër'],esati:['korridor','I njeh zombitë: 7 sekonda më shumë në korridor'],linda:['kush','E vëren kush po ndryshon brenda në lift'],arberi:['rryma','E kthen rrymën kur ndalet'],hamiti:['shkrepsa','Me shkrepsë sheh edhe pa rrymë'],zekri:['vend','Ngjeshet te këndi: nuk zë vend në lift']};
// sa gjasa ka dikush që zbret vetë nga shkallët; sa më poshtë të zbresë, aq më mirë
const SHK={vrapuesja:.62,roja:.58,faruku:.52,studenti:.52,puntori:.5,arberi:.48,dreni:.47,esati:.46,cima:.36,xhaviti:.45,blerimi:.44,strategi:.44,vajza:.42,infermierja:.42,mjeku:.4,gruaja:.38,hamiti:.38,genci:.35,biznesi:.34,valbona:.33,teuta:.33,zekri:.32,linda:.26,shefi:.18,plaku:.1,plaka:.06};
export const gjasa=(id,i,ndih)=>Math.max(.04,Math.min(.95,(SHK[id]??.4)+.42*i/(N0-1)+(ndih?.16:0)));

// ---------- kafshimi i fshehur dhe njollat e pafajshme: [ana e trupit, ngjyra, çka gjen drita]
// vendet ku mund ta ketë kafshimin secili, sipas rrobave që ka
export const FSHEH={biznesi:['dora','qafa'],plaku:['dora','menga'],plaka:['dora','barku'],studenti:['kofsha','kerciri','dora'],vrapuesja:['krahu','para'],gruaja:['menga','dora'],roja:['menga','dora'],infermierja:['barku','kofsha','para'],shefi:['menga','kofsha'],mjeku:['menga','barku'],vajza:['para','kerciri'],blerimi:['para','krahu'],teuta:['para','kofsha'],genci:['menga','barku'],valbona:['dora','qafa'],faruku:['dora','qafa'],linda:['menga','kofsha'],arberi:['menga','kofsha']};
export const NJOLLA={puntori:['para','vaj','Njollë e zezë në krah'],plaka:['dora','miell','Diçka e bardhë në duar'],shefi:['barku','miell','Diçka e bardhë në këmishë'],infermierja:['barku','gjak','Gjak në uniformë'],linda:['barku','vere','Njollë e kuqe në xhaketë'],teuta:['dora','miell','Pluhur i bardhë në duar'],arberi:['dora','djeg','Lëkurë e djegur në dorë'],faruku:['dora','vrag','Vragë në dorë'],roja:['barku','pis','Uniforma e grisur dhe e pistë']};
export const VK={dora:'në dorë',menga:'në mëngë',para:'në krah',krahu:'afër supit',barku:'në brinjë',kofsha:'në kofshë',kerciri:'në kërci',qafa:'në qafë'};
export const tekstK=(z,ve)=>ve=='nata'?'Njollë e kuqe '+VK[z]:(z=='menga'||z=='barku'||z=='kofsha'?'Gjak ':'Kafshim ')+VK[z];

// ---------- radha e kateve: çdo lojë del ndryshe. a: radha e vjetër, n: sa kate janë kaluar (ato nuk preken), R: rastësia, gj: sa shpesh gënjejnë, M: sa nga secili lloj, jo: kush është takuar tashmë (edhe ata që hynë prapa derës, para katit të vet)
export function radha(a=[],n=0,R=Math.random,gj=.5,M=NQ,jo=[]){
  const met=a.slice(0,n),left=a.slice(n),old=left.filter(e=>e.again),kush=e=>!/[DJ]/.test(e.k),used=new Set([...met,...old].filter(kush).map(e=>e.id).concat(jo)),pool=perziej(Object.keys(H).filter(id=>!VEQ.includes(id)&&!ME_TJETRIN.includes(id)&&!used.has(id)),R);
  const nr=k=>left.filter(e=>e.k==k&&!e.again&&!VEQ.includes(e.id)).length,past=({dr,kl,...e})=>e,mb=k=>left.filter(e=>e.k==k).map(past),sp=a.length?left.filter(e=>VEQ.includes(e.id)&&!e.again).map(e=>e.id):VEQ,Z4=perziej(['z1','z2','z3','z4'],R),nB=M.B-1;
  const h=a.length?nr('H'):M.H-VEQ.length,f=a.length?nr('F'):M.F,m=a.length?nr('M'):M.M;
  // zërat prapa derës: zakonisht njëri i vërtetë e tjetri i rremë, me radhë të rastit
  const t0=R()*2|0;
  const E=[...pool.splice(0,h).map(id=>({k:'H',id})),...pool.splice(0,f).map(id=>({k:'F',id})),...pool.splice(0,m).map(id=>({k:'M',id})),
    ...(a.length?mb('B').filter(e=>!e.again):['z5',...Z4.slice(0,nB)].map(id=>({k:'B',id}))),...(a.length?mb('D'):Array.from({length:M.D},(_,i)=>({k:'D',id:'dalja',z:Z4[(nB+i)%4],s:perziej(['bat','kuti','vegla'],R)}))),...(a.length?mb('J'):Array.from({length:M.J},(_,i)=>({k:'J',id:'z7',t:(i+t0)%2+1}))),
    ...old.map(past),...sp.map(id=>({k:'H',id,...(id=='strategi'?{s2:R()*3|0/* 0 dhe 1: dy bisedat në telefon, 2: me dy fëmijët e vet */}:{})}))];
  // kati i parë një njeri i zakonshëm; Strategi me kohë që lifti të ngecë pas tij; Besimi kur dera ka nevojë; kush e fsheh kafshimin me kohë që të ndryshojë; pa tri të njëjta rresht
  const prish=c=>{let g=0;const vd={D:[],F:[],J:[]};c.forEach((e,j)=>{const i=n+j,p=c[j-1]||(j==0?met[n-1]:null),q=c[j-2]||(j==1?met[n-1]:met[n-2]);vd[e.k]?.push(i);
    if(p&&p.k==e.k&&/[BDFJ]/.test(e.k))g+=3;if(p&&q&&p.k==e.k&&q.k==e.k)g++;if(p&&/[BDJ]/.test(e.k)&&/[BDJ]/.test(p.k)&&(q&&/[BDJ]/.test(q.k)||/[DJ]/.test(e.k+p.k)&&e.k!=p.k&&e.k+p.k!='BD'))g++;
    if(i==0&&(e.k!='H'||VEQ.includes(e.id)))g+=9;if(i==1&&/[BDFJ]/.test(e.k))g+=4;
    if(e.id=='strategi'&&(i<2||i>N0-5))g+=5;if(e.id=='zekri'&&!e.again&&(i<1||i>N0-3))g+=4;if(e.id=='puntori'&&!e.again&&(i<7||i>17))g+=4;if((e.id=='xhaviti'||e.id=='esati'||e.id=='cima')&&(i<2||i>N0-2))g+=4;
    if(e.k=='F'&&(i<2||i>18))g+=5;if(e.k=='D'&&(i<4||i>20))g+=5;if(e.k=='J'&&(i<6||i>N0-2))g+=5});
    if(!a.length){const[d,f,z]=[vd.D,vd.F,vd.J];if(d.length>1&&(d[1]-d[0]<7||d[0]>9))g+=4;if(f.length>1&&(f[1]-f[0]<4||f[0]>11))g+=3;if(z.length>1&&(z[1]-z[0]<5||z[0]>13))g+=3}return g};
  let d=null,bd=1e9;for(let z=0;z<12&&bd;z++){let c=perziej(E,R),g=prish(c);for(let t=0;t<1200&&g;t++){const i=R()*c.length|0,j=R()*c.length|0;if(i==j)continue;[c[i],c[j]]=[c[j],c[i]];const q=prish(c);if(q<=g)g=q;else[c[i],c[j]]=[c[j],c[i]]}if(g<bd){bd=g;d=c}}
  // krejt çka ndikon në vendim caktohet këtu, që loja e ditës të jetë e njëjtë për të gjithë
  d.forEach((e,j)=>{const i=n+j;if(e.k=='M'){if(!e.again)e.sg=perziej(Object.keys(SIGN),R).slice(0,i<10||R()<.5?2:1);e.gj=i>11&&R()<gj?1:0}if(e.k=='F'&&!e.vk){e.vk=nje(FSHEH[e.id],R);e.an=R()<.5?1:0}if(e.k=='H'&&NJOLLA[e.id]&&e.nj==null){e.nj=e.id=='puntori'||R()<.72?1:0;e.an=R()<.5?1:0}});
  // katet pa rrymë: njëri nga mesi, tjetri kah fundi
  const sa=(k,m)=>a.length?left.filter(e=>e[k]).length:m,ndr=sa('dr',M.dr),nkl=sa('kl',M.F?2:0);if(ndr){let L=[];const A=perziej(d.map((e,i)=>i).filter(i=>i+n>4&&i+n<N0-1&&/[HBM]/.test(d[i].k)&&!VEQ.includes(d[i].id)&&d[i].id!='z5'),R);for(const kr of[6,3,0]){L=[];for(const i of A)if(L.length<ndr&&L.every(x=>Math.abs(x-i)>kr))L.push(i);if(L.length==ndr)break}for(const i of L)d[i].dr=1}
  // edhe të shëndoshët kolliten nganjëherë (kl 1: vetëm dëgjohet, 2: pyetet menjëherë), që kolla të mos jetë gjithmonë shenjë
  if(nkl){const A=perziej([...Array(16).keys()],R).map(x=>x+6-n).filter(x=>x>=0&&x<d.length),x=A[0],y=nkl>1?A.find(y=>Math.abs(y-x)>5)??A[1]:null;for(const i of[x,y])if(d[i])d[i].kl=R()<.5?1:2}
  const q=[...met,...d];return q.length==N0?q:a}

// ---------- memoria e telefonit
const ls=()=>{try{return localStorage}catch{return{}}};
export const lexo=(k,d)=>{try{return JSON.parse(ls()[k]||'null')??d}catch{return d}},shkruaj=(k,v)=>{try{ls()[k]=JSON.stringify(v)}catch{}};
export const veshtirsia=v=>{if(v&&VE[v])shkruaj('lugatiV',v);const x=lexo('lugatiV','normal');return VE[x]?x:'normal'};

// ---------- fundet e lojës: titulli dhe si gjendet (i shihet lojtarit te lista)
export const FUND={krejt:['Asnjë derë e mbyllur','Shpëtoji krejt të 14 njerëzit.'],mire:['Ia dole','Shpëtoji së paku 8 njerëz.'],humbje:['Ia dole, po me humbje','Dil i gjallë me pak njerëz.'],vetem:['Zbrite vetëm','Dil pa askënd.'],
 pas:['Ata pas derës','Lëri jashtë 5 ose më shumë njerëz të shëndoshë.'],falje:['Gënjeshtra e falur','Shëroje dikë që e ka fshehur kafshimin dhe nxirre jashtë.'],shkallet:['Takimi te dalja','Së paku 5 veta të shpëtojnë nga shkallët.'],infekt:['Infeksioni doli jashtë','Dil bashkë me dikë që është kafshuar.'],
 dera:['Dera u thye','Dera nuk mban më.'],hyri:['Hyri brenda','Zombi hyn para se të mbyllet dera.'],brenda:['E le brenda','Lëre brenda dikë që shihet se është infektuar.'],lifti:['U kthye në lift','Dikush në lift bëhet zombi.'],jehona:['Zëri i rremë','Hapja derën Jehonës.'],korridori:['Nuk u ktheve me kohë','Mbetu jashtë, në korridor.'],terri:['Në terr','Zombi të zë pa rrymë.']};
// ---------- shenjat që fitohen
export const SHENJA={jashte:['Askush jashtë','Kryeje lojën pa e lënë jashtë asnjë njeri të shëndoshë.'],dera90:['Dera mbi 90%','Arrije katin zero me derën mbi 90%.'],krejt:['Të katërmbëdhjetët','Shpëtoji krejt të 14 njerëzit.'],syri:['Syri i mprehtë','Gjeje një kafshim të fshehur me prozhektor.'],mjeku:['Me kohë','Shëroje dikë para se të bëhet zombi.'],kolla:['Kolla e parë','Nxirre dikë të kafshuar nga lifti para se të ndryshojë.'],terr:['Pa dritë','Kaloje një kat pa rrymë me prozhektor të fikur.'],jehona:['Veshi i mirë','Njihe zërin e rremë dhe mos ia hap derën.'],kthimi:['Rasti i dytë','Hapja derën dikujt që e pate lënë jashtë.'],duar:['Duar plot','Merri krejt sendet në një dalje.'],shkallet:['Rruga tjetër','Tre veta të shpëtojnë nga shkallët në një lojë.'],pyetje:['Pa fjalë','Zbrit 8 kate pa bërë asnjë pyetje.'],nata:['Nata e fundit','Dil i gjallë në vështirësinë “Nata e fundit”.'],dite:['Tri ditë rresht','Luaje lojën e ditës tri ditë rresht.'],fundet:['Shumë funde','Shihi 8 funde të ndryshme.']};
export const fitimet=()=>lexo('lugatiA',{}),fundet=()=>lexo('lugatiF',{});
// kthen true vetëm herën e parë
export const fito=k=>{const a=fitimet();if(a[k]||!SHENJA[k])return false;a[k]=Date.now();shkruaj('lugatiA',a);return true},fundi=k=>{const f=fundet(),i=!f[k];f[k]=(f[k]||0)+1;shkruaj('lugatiF',f);return i};

// ---------- loja e ditës: dita ndërrohet në mesnatë në Kosovë, për krejt lojtarët njësoj
export const sot=(t=Date.now())=>{try{return new Intl.DateTimeFormat('en-CA',{timeZone:'Europe/Belgrade',year:'numeric',month:'2-digit',day:'2-digit'}).format(t)}catch{return new Date(t+36e5).toISOString().slice(0,10)}};
export const data=(d,v)=>{const[y,m,x]=d.split('-');return v?x.replace(/^0/,'')+' '+['janar','shkurt','mars','prill','maj','qershor','korrik','gusht','shtator','tetor','nëntor','dhjetor'][m-1]:x+'.'+m+'.'+y};
export const dita=()=>{const x=lexo('lugatiD',null),d=sot();return x&&x.d==d?x:null};
// numërohet vetëm loja e parë e ditës; rr: sa ditë rresht
export const ruajDiten=o=>{const p=lexo('lugatiD',null),d=o.d||sot();if(p&&p.d>=d)return p.d==d?p:{...o,rr:1};const dje=new Date(Date.parse(d+'T12:00:00Z')-864e5).toISOString().slice(0,10),rr=p&&p.d==dje?(p.rr||1)+1:1,q={...o,d,rr};shkruaj('lugatiD',q);return q};
// 24 katet në tri rreshta: vendim i mirë, gabim, kati pa u arritur
export const rezultati=(q,url)=>{const s=[...q.h].map(c=>c=='1'?'🟩':c=='0'?'🟥':'⬛'),R=[0,8,16].map(i=>s.slice(i,i+8).join('')).join('\n');return'LUGATI, loja e ditës '+data(q.d)+'\n'+(q.w?q.n+' nga '+NP+' të shpëtuar, dera '+q.hp+'%':'U ndala në katin '+q.k)+'\n'+R+'\n'+url};
