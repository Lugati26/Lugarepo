// Shader-at. Formulat e ndriçimit ndjekin MeshStandardMaterial të three.js r170 (MIT, © Three.js Authors),
// të shkruara shkurt për këtë lojë; lëkura, infeksioni, llambat e pjekura dhe kamera janë të lojës.
package lugati.gl

object Shader {
    val ATTR = arrayOf("aP", "aN", "aU", "aU1", "aC", "aBI", "aBW")

    private const val KOKA = """precision highp float;precision highp int;precision highp sampler2D;precision highp samplerCube;precision highp sampler2DShadow;
"""

    // kulmet: lëkura me kocka, format e fytyrës, llastiku i gojës
    const val VS = KOKA + """
in vec3 aP;in vec3 aN;in vec2 aU;in vec2 aU1;in vec3 aC;in uvec4 aBI;in vec4 aBW;
uniform mat4 uM,uVP;uniform mat4 uV;uniform vec4 uUM;uniform mat4 uSM;uniform float uNB;
out vec3 vV,vN;out vec2 vU,vU1;out vec3 vC,vWP,vBP;out vec4 vSC;
#ifdef SKIN
uniform sampler2D uKo;
vec4 r0=vec4(0.),r1=vec4(0.),r2=vec4(0.);
void kocka(uint i,float q){int o=int(i)*3;r0+=texelFetch(uKo,ivec2(o,0),0)*q;r1+=texelFetch(uKo,ivec2(o+1,0),0)*q;r2+=texelFetch(uKo,ivec2(o+2,0),0)*q;}
#endif
#ifdef MORPH
uniform sampler2D uMo;uniform int uMoN,uMoV;uniform vec2 uMoI[16];
#endif
#ifdef SPRITE
uniform mat4 uPj;uniform vec2 uSpS;
#endif
void main(){
 vec3 p=aP,n=aN;
#ifdef MORPH
 for(int k=0;k<uMoN;k++){int t=int(uMoI[k].x)*uMoV+gl_VertexID;p+=texelFetch(uMo,ivec2(t&1023,t>>10),0).xyz*uMoI[k].y;}
#endif
#ifdef MHEAD
 {vec2 q=(aU-vec2(.069,.8125))/vec2(.034,.045);float k=1.-smoothstep(.55,1.05,dot(q,q));p.yz-=vec2(.0045,.004)*k;}
#endif
 vBP=aP;vU=aU;vU1=aU1;vC=aC;
#ifdef UVM
 vU=aU*uUM.zw+uUM.xy;
#endif
#ifdef SPRITE
 vec4 mv=uV*vec4(uM[3].xyz,1.);mv.xy+=aP.xy*uSpS;vV=-mv.xyz;vN=vec3(0.,0.,1.);gl_Position=uPj*mv;return;
#endif
#ifdef SKIN
 kocka(aBI.x,aBW.x);if(aBW.y>0.)kocka(aBI.y,aBW.y);if(aBW.z>0.)kocka(aBI.z,aBW.z);if(aBW.w>0.)kocka(aBI.w,aBW.w);
 vec4 p4=vec4(p,1.),w=vec4(dot(r0,p4),dot(r1,p4),dot(r2,p4),1.);vec3 wn=vec3(dot(r0.xyz,n),dot(r1.xyz,n),dot(r2.xyz,n));
#else
 vec4 w=uM*vec4(p,1.);mat3 m3=mat3(uM);
 vec3 wn=m3*(n/vec3(dot(m3[0],m3[0]),dot(m3[1],m3[1]),dot(m3[2],m3[2])));
#endif
#ifdef FLIPN
 wn=-wn;
#endif
 vWP=w.xyz;vV=-(uV*w).xyz;vN=mat3(uV)*wn;
 vSC=uSM*vec4(w.xyz+normalize(wn)*uNB,1.);
 gl_Position=uVP*w;
}"""

    const val BAZE = KOKA + """
in vec2 vU;in vec3 vC;out vec4 o;uniform vec3 uCol;uniform float uOp,uAT;
#ifdef MAP
uniform sampler2D uMap;
#endif
void main(){vec4 c=vec4(uCol,uOp);
#ifdef MAP
 c*=texture(uMap,vU);
#endif
#ifdef VCOL
 c.rgb*=vC;
#endif
#ifdef ATEST
 if(c.a<uAT)discard;
#endif
#ifndef TRANSP
 c.a=1.;
#endif
 o=c;}"""

    const val HIJE = KOKA + """
in vec2 vU;
#ifdef ATEST
uniform sampler2D uMap;uniform float uAT;
#endif
void main(){
#ifdef ATEST
 if(texture(uMap,vU).a<uAT)discard;
#endif
}"""

    // infeksioni: zbehje, vena, kafshim, sy; e njëjta llogari si në faqe
    private const val INF = """
#ifdef INFECT
uniform vec4 uInf;uniform float uTurn;uniform vec4 uBP;uniform sampler2D iA,iB,iN;float iW=0.;
#ifdef MK
uniform vec3 uBA,uBB;uniform vec4 uBK;
#else
const vec3 uBA=vec3(.085,.006,.005),uBB=vec3(.016,.0022,.002);const vec4 uBK=vec4(0.);
#endif
float h31(vec3 p){p=fract(p*.1031);p+=dot(p,p.zyx+31.32);return fract((p.x+p.y)*p.z);}
float vn(vec3 p){vec3 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(mix(h31(i),h31(i+vec3(1,0,0)),f.x),mix(h31(i+vec3(0,1,0)),h31(i+vec3(1,1,0)),f.x),f.y),mix(mix(h31(i+vec3(0,0,1)),h31(i+vec3(1,0,1)),f.x),mix(h31(i+vec3(0,1,1)),h31(i+vec3(1,1,1)),f.x),f.y),f.z);}
float fb(vec3 p){return vn(p)*.5+vn(p*2.1+7.)*.27+vn(p*4.3+3.)*.15+vn(p*9.1)*.08-.5;}
#endif
"""

    val STD = KOKA + """
#define PI 3.141592653589793
#define RPI .3183098861837907
#define sat(a) clamp(a,0.,1.)
in vec3 vV,vN;in vec2 vU,vU1;in vec3 vC,vWP,vBP;in vec4 vSC;out vec4 o;
uniform mat4 uV;uniform vec3 uCol,uEm;uniform float uOp,uAT,uRo,uMe,uEI;uniform vec2 uNS;
uniform sampler2D uMap,uNor,uOrm,uEmM,uLM;uniform samplerCube uEnv;
uniform int uPn;uniform vec3 uPp[4],uPc[4];uniform vec2 uPd[4];
uniform vec3 uSp,uSd,uSc;uniform vec4 uSk;uniform sampler2D uSMap;uniform sampler2DShadow uSh;uniform vec2 uSB;
#ifdef BUMP
uniform sampler2D uBm;uniform vec3 uBs;
#endif
#ifdef LIT
uniform vec3 uL[3];uniform vec3 uLP[3];uniform vec3 uLS;uniform vec3 uBox[3];vec3 gN;
vec3 bpj(vec3 r){vec3 a=(uBox[1]-vWP)/r,b=(uBox[0]-vWP)/r,m=max(a,b);float t=min(min(m.x,m.y),m.z);return normalize(vWP+r*max(t,.05)-uBox[2]);}
#endif
#ifdef NJERI
uniform float uSkin;uniform vec3 uTint,uCloth;float skM=0.,gM=1.;vec3 gN0;
#ifdef PRINT
uniform sampler2D uPr;
#endif
""" + INF + """
#endif
vec3 itd(vec3 d){return normalize((vec4(d,0.)*uV).xyz);}
float hije(){vec3 p=vSC.xyz/vSC.w;p.z+=uSB.x;if(p.x<0.||p.x>1.||p.y<0.||p.y>1.||p.z>1.)return 1.;
 // nëntë mostra dylineare, të mbledhura në katër lexime
 float S=uSB.y;vec2 q=p.xy*S+.5,k=floor(q)-1.,f=q-floor(q);vec2 a=(k-.5+1./(2.-f))/S,b=(k+1.5+f/(1.+f))/S,wa=2.-f,wb=1.+f;
 return(texture(uSh,vec3(a.x,a.y,p.z))*wa.x*wa.y+texture(uSh,vec3(b.x,a.y,p.z))*wb.x*wa.y+texture(uSh,vec3(a.x,b.y,p.z))*wa.x*wb.y+texture(uSh,vec3(b.x,b.y,p.z))*wb.x*wb.y)/9.;}
float lodR(float r){return r<.09?max(0.,(r-.0525)/.0375):r<.15?1.+(r-.09)/.06:r<.28?2.+(r-.15)/.13:r<.5?3.+(r-.28)/.22:r<.8?4.+(r-.5)/.3:5.+(r-.8)/.2;}
vec3 env(vec3 d,float r){return textureLod(uEnv,d,lodR(r)).rgb;}
vec3 dif,spc;float rgh,f90=1.;vec3 dD=vec3(0.),dS=vec3(0.);
void drite(vec3 N,vec3 E,vec3 L,vec3 col){
 float nl=sat(dot(N,L));
#ifdef NJERI
 vec3 nR=normalize(mix(N,gN0,.75*skM)),nG=normalize(mix(N,gN0,.35*skM));vec3 wr=vec3(.21,.09,.05)*skM;vec3 sN=clamp((vec3(dot(nR,L),dot(nG,L),dot(N,L))+wr)/(1.+wr),0.,1.);
 dD+=sN*col*RPI*dif;
#else
 dD+=nl*col*RPI*dif;
#endif
 if(nl<=0.)return;
 float a=rgh*rgh,a2=a*a;vec3 H=normalize(L+E);float nv=sat(dot(N,E)),nh=sat(dot(N,H)),vh=sat(dot(E,H));
 float fr=exp2((-5.55473*vh-6.98316)*vh);vec3 F=spc*(1.-fr)+f90*fr;
 float gv=nl*sqrt(a2+(1.-a2)*nv*nv),gl=nv*sqrt(a2+(1.-a2)*nl*nl),V=.5/max(gv+gl,1e-6),dn=nh*nh*(a2-1.)+1.,D=RPI*a2/(dn*dn);
 dS+=nl*col*F*(V*D);}
float larg(float d,float c,float k){float f=1./max(pow(d,k),.01);if(c>0.){float x=d/c;x*=x;x=sat(1.-x*x);f*=x*x;}return f;}
void main(){
 vec4 dc=vec4(uCol,uOp);
#ifdef MAP
 dc*=texture(uMap,vU);
#endif
#ifdef VCOL
 dc.rgb*=vC;
#endif
#if defined(INFECT)&&defined(IEYE)
 {vec3 ia=texture(iA,vU).rgb;float e=max(uInf.w,uTurn);dc.rgb*=mix(vec3(1.),vec3(.86,.70,.55),min(1.,e*1.2)*(1.-ia.g));dc.rgb=mix(dc.rgb,vec3(.30,.012,.008),ia.r*min(.92,e*1.5));
 float k=ia.g*max(uTurn,smoothstep(.35,1.,uInf.w));dc.rgb=mix(dc.rgb,vec3(.44,.50,.47),k*.9);}
#endif
#ifdef ATEST
 if(dc.a<uAT)discard;
#endif
 float ro=uRo,me=uMe;
#if defined(NMR)
 ro=uRo*texture(uNor,vU).b;
#endif
#ifdef ORM
 vec4 orm=texture(uOrm,vU);ro*=orm.g;
#ifdef NJERI
 skM=orm.b*uSkin;{
#ifdef PRINT
 float pl=dot(dc.rgb,vec3(.33)),pm=texture(uPr,vU*3.).r*(1.-smoothstep(.05,.35,skM))*smoothstep(.98,1.0,vBP.y);
#endif
 dc.rgb*=mix(uCloth,uTint,skM);
#ifdef PRINT
 dc.rgb=mix(dc.rgb,vec3(.50,.50,.53)*(.75+min(.5,pl)),pm*.92);
#endif
 }
#ifdef MHEAD
 if(vU.x<.21&&vU.y>.596){vec2 q=(vU-vec2(.069,.8125))/vec2(.034,.045);float tn=1.-smoothstep(.85,1.15,dot(q,q)),wh=smoothstep(.05,.22,dc.g)*(1.-tn);
  dc.rgb*=mix(mix(vec3(.42,.34,.33),vec3(.60,.55,.47),wh),vec3(3.3,2.0,1.8),tn);ro=.6;gM=mix(.12,.45,wh);skM*=1.-wh;}
#endif
#endif
#endif
#ifdef INFECT
 {vec3 c=dc.rgb;float n=fb(vBP*16.),n2=fb(vBP*5.+9.),pal=clamp(uInf.x*.8+uTurn*.5,0.,1.),g=dot(c,vec3(.25,.62,.13));
 vec3 dd=mix(vec3(g),c,.38-.2*uTurn)*vec3(.80,.83,.66)*(1.+n*.3);dd*=mix(vec3(1.),vec3(.62,.40,.46),smoothstep(.02,.28,n2)*(.35+.35*uTurn));c=mix(c,dd,skM*pal);
#ifdef IHEAD
 vec3 ia=texture(iA,vU).rgb;vec4 ib=texture(iB,vU);
 c*=1.-skM*ia.g*(.5*uInf.x+.45*uTurn)*vec3(.72,1.,.98);c*=mix(vec3(1.),vec3(.5,.36,.34),skM*ia.b*(.25*uInf.x+.6*uTurn));
 float v=min(1.,ia.r*(uInf.y*1.05+uTurn*.6));c*=mix(vec3(1.),vec3(.13,.12,.25),skM*v*.85);iW=skM*v*.5;
 float bz=step(1.-vU.y,.485)*step(vU.x,.47),al=max(0.,(ib.a-.035)/.965)*mix(uTurn,uInf.z*(1.-uBK.y),bz);al=smoothstep(.12,.6,al);c=mix(c,ib.rgb*(1.+n*.4),al*.96);ro=mix(ro,.27,al);skM*=1.-al;iW=max(iW,al);
#endif
 if(uBP.w>0.){vec3 d=vBP-uBP.xyz;
#ifdef KEMBE
  d.x=abs(vBP.x)-uBP.x;
#endif
  d.y*=mix(d.y<0.?.5:1.7,1.,uBK.z);float l=length(d)/uBP.w,f=1.-l+(n*.75+fb(vBP*vec3(34.,4.,34.))*.5)*(1.-.88*uBK.z),a=smoothstep(0.,.14-.09*uBK.z,f)*smoothstep(0.,.2,uInf.z);c*=mix(vec3(1.),vec3(1.02,.50,.46),skM*uBK.x*smoothstep(2.3,.9,l+n)*.85);
#ifdef IHEAD
  a*=smoothstep(1.50,1.44,vBP.y);
#endif
  c=mix(c,mix(uBA,uBB,smoothstep(.1,.8,f+n*(1.-uBK.z)))*(1.+n*.5*(1.-.7*uBK.z)),a*.95);ro=mix(ro,.66+.24*uBK.z,a);skM*=1.-a;}
#ifndef IHEAD
 {float f=uTurn*1.5-1.5+smoothstep(.42,.7,abs(vBP.x))*1.1+n*.9,a=smoothstep(0.,.2,f);c=mix(c,mix(vec3(.085,.006,.005),vec3(.016,.0022,.002),smoothstep(.1,.7,f)),a*.9);ro=mix(ro,.4,a);}
#endif
 dc.rgb=c;}
#endif
 float fd=gl_FrontFacing?1.:-1.;vec3 N=normalize(vN);
#ifdef DYJA
 N*=fd;
#endif
 vec3 N0=N;
#ifdef NJERI
 gN0=N;
#endif
#ifdef BUMP
 {vec2 b0=vU*uBs.yz;float h0=texture(uBm,b0).x,hx=uBs.x*(texture(uBm,b0+dFdx(b0)).x-h0),hy=uBs.x*(texture(uBm,b0+dFdy(b0)).x-h0);vec3 r1=cross(normalize(dFdy(-vV)),N),r2=cross(N,normalize(dFdx(-vV)));float dt=dot(normalize(dFdx(-vV)),r1)*fd;N=normalize(abs(dt)*N-sign(dt)*(hx*r1+hy*r2));}
#endif
#ifdef NOR
 {vec3 q0=dFdx(-vV),q1=dFdy(-vV);vec2 s0=dFdx(vU),s1=dFdy(vU);vec3 a=cross(q1,N),b=cross(N,q0),T=a*s0.x+b*s1.x,B=a*s0.y+b*s1.y;float det=max(dot(T,T),dot(B,B)),sc=det==0.?0.:inversesqrt(det);T*=sc;B*=sc;
#ifdef DYJA
 T*=fd;B*=fd;
#endif
#ifdef LIT
 gN=N;vec3 mn;mn.xy=texture(uNor,vU).xy*2.-1.;mn.z=sqrt(max(.05,1.-dot(mn.xy,mn.xy)));
#elif defined(NMR)
 vec3 mn;mn.xy=texture(uNor,vU).xy*2.-1.;mn.z=1.;
#else
 vec3 mn=texture(uNor,vU).xyz*2.-1.;
#endif
 mn.xy*=uNS;N=normalize(T*mn.x+B*mn.y+N0*mn.z);
#if defined(INFECT)&&defined(IHEAD)
 {vec2 q=(texture(iN,vU).xy*2.-1.)*vec2(1.,-1.);q*=max(iW,0.);N=normalize(N+T*q.x+B*q.y);}
#endif
 }
#elif defined(LIT)
 gN=N;
#endif
 vec3 em=uEm;
#ifdef EMM
 em*=texture(uEmM,vU).rgb;
#endif
 dif=dc.rgb*(1.-me);vec3 dx=max(abs(dFdx(N0)),abs(dFdy(N0)));rgh=min(max(ro,.0525)+max(max(dx.x,dx.y),dx.z),1.);spc=mix(vec3(.04),dc.rgb,me);
#ifdef NJERI
 spc*=gM;f90*=gM;
#endif
 vec3 E=normalize(vV),iD=vec3(0.),iS=vec3(0.);
#ifndef LIT
 for(int i=0;i<uPn;i++){vec3 l=uPp[i]+vV;float d=length(l);if(d<uPd[i].x)drite(N,E,l/d,uPc[i]*larg(d,uPd[i].x,uPd[i].y));}
#endif
 if(uSk.x>0.){vec3 l=uSp+vV;float d=length(l);l/=d;float s=smoothstep(uSk.z,uSk.w,dot(l,uSd));if(s>0.&&d<uSk.x){vec3 c=uSc*(s*larg(d,uSk.x,uSk.y));
  vec3 q=vSC.xyz/vSC.w;if(all(lessThan(abs(q*2.-1.),vec3(1.))))c*=texture(uSMap,q.xy).rgb;
#ifdef SHAD
  c*=hije();
#endif
  drite(N,E,l,c);}}
 vec3 irr=vec3(0.),ibl=vec3(0.),rad=vec3(0.);
#ifdef LMAP
 {vec3 q=texture(uLM,vU1).rgb;
#ifdef LIT
 q*=q*uLS;vec3 rr;for(int i=0;i<3;i++){vec3 P=uLP[i];if(i==1&&P.z<-1.&&vWP.z<-7.2)P.z=-9.;vec3 Ld=normalize((uV*vec4(P,1.)).xyz+vV);rr[i]=clamp((.3+max(dot(N,Ld),0.))/(.3+max(dot(gN,Ld),0.)),.35,1.8);}
 q*=rr;irr+=(uL[0]*q.r+uL[1]*q.g+uL[2]*q.b)*PI;
#else
 irr+=q;
#endif
 }
#endif
#ifdef ENV
 {vec3 r=normalize(mix(reflect(-E,N),N,rgh*rgh));r=itd(r);
#ifdef LIT
 r=bpj(r);
#else
 ibl=env(itd(N),1.)*uEI*PI;
#endif
 rad=env(r,rgh)*uEI;}
#endif
 iD=irr*RPI*dif;
 {float nv=sat(dot(N,E));vec4 r=rgh*vec4(-1.,-.0275,-.572,.022)+vec4(1.,.0425,1.04,-.04);float a4=min(r.x*r.x,exp2(-9.28*nv))*r.x+r.y;vec2 fab=vec2(-1.04,1.04)*a4+r.zw;
 vec3 Fs=spc*fab.x+f90*fab.y;float Em=1.-(fab.x+fab.y);vec3 Fa=spc+(1.-spc)*.047619,ms=Fs*Fa/(1.-Em*Fa)*Em,tt=Fs+ms,ci=ibl*RPI;
 iS=rad*Fs+ms*ci;iD+=dif*(1.-max(max(tt.r,tt.g),tt.b))*ci;}
 vec3 c=dD+iD+dS+iS+em;
#ifndef TRANSP
 dc.a=1.;
#endif
 o=vec4(c,dc.a);}
"""

    const val VSQ = KOKA + "out vec2 v;void main(){vec2 p=vec2(float((gl_VertexID<<1)&2),float(gl_VertexID&2));v=p;gl_Position=vec4(p*2.-1.,0.,1.);}"
    // shkëlqimi rreth dritave
    const val TURBULL = KOKA + """in vec2 v;out vec4 o;uniform sampler2D t;uniform vec2 d;uniform float b;vec3 g(vec2 q){vec3 c=min(texture(t,v+q*d).rgb,vec3(12.));if(b>0.){float l=max(c.r,max(c.g,c.b));c*=smoothstep(.75,2.2,l);}return c;}
void main(){vec3 s=g(vec2(0))*.227;s+=(g(vec2(1.385))+g(vec2(-1.385)))*.316;s+=(g(vec2(3.231))+g(vec2(-3.231)))*.0703;o=vec4(s,1.);}"""
    // kamera me trup: thjerrëz, zhurmë, ngjyra
    const val FUND = KOKA + """uniform sampler2D t,b1,b2;uniform float tm,ex,gr,as,hu,fl,dw;uniform vec2 px;in vec2 v;out vec4 o;float h(vec2 p){vec3 q=fract(vec3(p.xyx)*.1031);q+=dot(q,q.yzx+33.33);return fract((q.x+q.y)*q.z);}
vec3 aces(vec3 x){x*=.62;const mat3 a=mat3(.59719,.076,.0284,.35458,.90834,.13383,.04823,.01566,.83777),b=mat3(1.60475,-.10208,-.00327,-.53108,1.10813,-.07276,-.07367,-.00605,1.07602);x=a*x;x=(x*(x+.0245786)-.000090537)/(x*(.983729*x+.4329510)+.238081);return clamp(b*x,0.,1.);}
void main(){vec2 c=v-.5;float r2=dot(c*vec2(as,1.),c*vec2(as,1.))/(.25*max(1.,as*as));vec2 u=.5+c*(.962+.038*r2);float ca=.0016*r2;vec3 x=vec3(texture(t,.5+(u-.5)*(1.+ca)).r,texture(t,u).g,texture(t,.5+(u-.5)*(1.-ca)).b);
vec3 n=(texture(t,u+vec2(px.x,0.)).rgb+texture(t,u-vec2(px.x,0.)).rgb+texture(t,u+vec2(0.,px.y)).rgb+texture(t,u-vec2(0.,px.y)).rgb)*.25;x=max(vec3(0.),x+(x-n)*.35);
x+=texture(b1,u).rgb*.10+texture(b2,u).rgb*.16;x*=ex*(1.-.42*r2*r2-.12*r2);float l=dot(x,vec3(.3,.6,.1));x=mix(vec3(l),x,.93);x=aces(x);x=mix(x,x*vec3(1.25,.55,.5)+vec3(.05,0.,0.),hu*smoothstep(.15,1.,r2));
float g=h(gl_FragCoord.xy+fract(tm)*917.)-.5,g2=h(floor(gl_FragCoord.xy*.5)+fract(tm*1.7)*531.)-.5;x+=(g*.55+g2*.6)*gr*(.006+.036*sqrt(max(0.,dot(x,vec3(.33))))*(1.-.6*dot(x,vec3(.33))));x=mix(x,vec3(1.,.93,.8),dw);x+=fl;o=vec4(pow(clamp(x,0.,1.),vec3(1./2.2)),1.);}"""
    // pasqyra: pamja e kthyer me pluhur, gjurmë gishtash dhe gërvishtje
    const val VSP = KOKA + "in vec3 aP;in vec2 aU;uniform mat4 uM,uVP,uTM;out vec4 vT;out vec2 vP;void main(){vP=aU;vT=uTM*vec4(aP,1.);gl_Position=uVP*uM*vec4(aP,1.);}"
    const val PASQ = KOKA + """uniform sampler2D tD;in vec4 vT;in vec2 vP;out vec4 o;float h(vec2 p){return fract(sin(dot(p,vec2(12.98,78.23)))*43758.5);}float n(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h(i),h(i+vec2(1,0)),f.x),mix(h(i+vec2(0,1)),h(i+vec2(1,1)),f.x),f.y);}
void main(){vec4 b=textureProj(tD,vT);float d=n(vP*3.)*n(vP*11.),e=smoothstep(.5,.40,abs(vP.x-.5))*smoothstep(.5,.40,abs(vP.y-.5));float s=smoothstep(.985,1.,n(vec2(vP.x*90.+vP.y*30.,vP.y*7.)));o=vec4(b.rgb*(.80+.1*e)*vec3(.95,.985,.96)*(1.-d*.35)+vec3(.012,.012,.011)*d+s*.03,1.);}"""
}
