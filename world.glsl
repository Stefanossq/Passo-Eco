uniform sampler2D gardens,panels;
uniform float musicTime,ending;
uniform vec3 slabs[8];
uniform vec4 switches;
uniform vec2 trail[15];
const vec3 honey=vec3(1.,.72,.36), mint=vec3(.43,.96,.77);
float box(vec3 p,vec3 b){vec3 q=abs(p)-b;return max(q.x,max(q.y,q.z));}
float gate(vec3 p){return length(vec2(p.x,max(p.y-3.,0.)));}
vec2 room(vec3 p){
 float dist=min(box(p-vec3(0,-4.,4.),vec3(6.,4.,4.)),box(p-vec3(0,-4.,-12.),vec3(6.,4.,4.)));
 float mat=1.;
 if(p.z< -7.){
  float stair=99.;
  for(int j=1;j<=7;j++){
    float z=-9.-.4*float(j);
    stair=min(stair,box(p-vec3(0.,.15*float(j)-1.,(z-16.)*.5),vec3(5.97,1.,(16.+z)*.5)));
  }
  if(stair<dist){dist=stair;mat=2.;}
  float arch=max(abs(gate(p)-1.79)-.226,abs(p.z+13.3)-.37);
  if(arch<dist){dist=arch;mat=3.;}
 }
 if(state.w!=3.){
   vec3 pillar=vec3(abs(p.x)-4.42,p.y,p.z+12.45);
   float height=2.56;
   float spire=box(pillar-vec3(0.,height*.5,0.),vec3(.26,height*.5,.26));
   if(spire<dist){dist=spire;mat=8.;}
   float jewel=(dot(abs(pillar-vec3(0.,height+.62+.09*sin(state.y*2.),0.)),vec3(1.,.58,1.))-.224)*.62;
   if(jewel<dist){dist=jewel;mat=9.;}
 }
 float pad=box(p-vec3(plate.x,.035,plate.y),vec3(.78,.04,.78));
 if(pad<dist){dist=pad;mat=4.;}
 if(p.z<2.&&p.z> -10.){
  for(int j=0;j<8;j++){
  float i=float(j);
  vec3 slab=slabs[j];
  float u=smoothstep(0.,1.,slab.z);
  vec3 board=p-vec3(slab.x,-.101-4.8*(1.-u),-i-.5);
  if(state.w==3.){
   float a=(1.-u)*1.54*(j%2==0?1.:-1.);
   board.yz=mat2(cos(a),sin(a),-sin(a),cos(a))*board.yz;
  }
  float tile=box(board,vec3(slab.y,.103,.484));
  if(slab.y>0.&&u>.001&&tile<dist){dist=tile;mat=5.;}
  }
 }
 if(switches.x>.5){
   float a=box(p-vec3(0.,.035,1.55),vec3(.69,.04,.69));
   if(a<dist){dist=a;mat=6.;}
 }
 if(abs(switches.y)>.5){
   float a=box(p-vec3(switches.y*1.78,.035,-4.),vec3(.66,.04,.66));
   if(a<dist){dist=a;mat=7.;}
 }
 return vec2(dist,mat);
}
vec3 normalAt(vec3 p){
 vec2 a=vec2(.004,0.);
 return normalize(vec3(room(p+a.xyy).x-room(p-a.xyy).x,room(p+a.yxy).x-room(p-a.yxy).x,room(p+a.yyx).x-room(p-a.yyx).x));
}
float hash(vec2 p){return fract(sin(dot(p,vec2(73.11,51.79)))*3248.61);}
bool garden(){return state.w==4.||state.w==5.;}
float pulse(){return exp(-fract(musicTime*2.)*5.);}
vec3 sky(vec3 rd){
 // Projeção angular. A paisagem acompanha a rotação sem deslizar com os passos.
 float yaw=atan(rd.x,-rd.z);
 float u=.5+.5*sin(yaw*2.);
 float v=clamp(.223-asin(rd.y)*1.03,.014,.984);
 vec2 uv=vec2(u*.985+.007,v);
 if(garden()){
   vec3 skyCol=texture(gardens,uv).rgb;
   return mix(skyCol,vec3(.79,.94,1.),smoothstep(.77,1.,v)*.76);
 }
 if(state.w==2.)uv.y+=.007*sin(state.y*.67+uv.x*10.);
 if(ending>0.)uv=vec2(.5+.47*sin(yaw),clamp(.498-asin(rd.y)*1.14,.015,.98));
 vec2 panel=vec2(state.w==2.||state.w==6.?1.:0.,state.w>=3.?1.:0.);
 vec3 col=texture(panels,(panel+uv)*.5).rgb;
 if(state.w==2.){
  float h=uv.y-.18-.053*sin(uv.x*14.+state.y*.35);
  col+=vec3(.015,.15,.13)*exp(-abs(h)*21.)*(.65+.35*sin(uv.x*166.+state.y));
 }
 return col;
}
vec3 bank(vec3 p,vec3 c){
 float x=abs(p.x),y=p.y;
 float ribbon=abs(x-4.53);
 float h=hash(vec2(floor(p.x*20.),1.));
 float rocks=hash(floor(p.xy*vec2(2.5,3.)));
 c*=.74+.26*rocks;
 float leaf=hash(floor(p.xy*vec2(36.,25.)));
 if(y>-.32-.94*h*h-.25*leaf&&x>1.45){
   c=mix(vec3(.144,.38,.207),vec3(.63,.84,.19),clamp(.54+.6*y+leaf*.58,0.,1.));
 }
 if(ribbon<.386+.055*h){
    float flow=.5+.5*sin(x*81.+sin(13.*x)*2.+3.*y+state.y*5.);
    float white=pow(.5+.5*sin(12.*y+state.y*19.+sin(24.*x)*6.),5.);
    c=mix(vec3(.065,.66,.88),vec3(.65,1.,1.),h*.54+flow*.44);
    c+=vec3(.42,.27,.16)*(white*.43+smoothstep(.24,.43,ribbon)+exp(y*7.));
 }
 return mix(c,vec3(.69,.91,1.),smoothstep(-3.5,-.39,y)*-.96+.98);
}
vec3 groundLight(vec3 c,vec3 p,vec3 n,vec3 rd,float m){
 bool night=state.w==2.;
 if(garden()&&m==1.&&n.z>.8&&p.z< -7.9)return bank(p,c);
 if(m==3.||m==4.||m>=6.)return c;
 if(n.y<.7)return night?c*vec3(.31,.34,.56):c;
 vec2 st=p.xz/.88;
 vec2 edge=.5-abs(fract(st)-.5);
 float seam=min(edge.x,edge.y);
 if(m==1.)c*=.895+.105*smoothstep(.0,.009,seam);
 float grit=hash(floor(p.xz*248.));
 float glint=pow(max(0.,dot(reflect(rd,n),normalize(vec3(-.25,.26,-1.)))),54.);
 if(night){
    c*=vec3(.242,.266,.544);
    c+=vec3(.27,.32,.58)*glint;
    c+=vec3(.93,.58,.26)*exp(-abs(p.x)*1.8)*.6;
 }else if(state.w==3.){
    c=mix(c,c*vec3(1.21,.65,.59),.69)+.092*(grit-.5);
 }else{
    if(garden())c*=vec3(1.,.99,1.084);
    if(state.w==6.)c*=vec3(1.,.78,.84);
    c+=honey*glint*(.24+.06*grit);
    c+=vec3(.09,.035,.012)*exp(-seam*36.);
 }
 if(m==1.){
   float radius=length(p.xz-plate);
   float ring=fract(musicTime*.5);
   c+=mint*exp(-abs(radius-.7-ring*1.32)*100.)*(1.-ring)*state.x;
   c+=mint*.54*exp(-radius*1.15)*(.74+.26*pulse());
   if(garden()&&abs(p.x)>4.95){
     float r=hash(floor(p.xz*10.));
     float g=smoothstep(5.,5.52,abs(p.x)+.23*r);
     c=mix(c,mix(vec3(.24,.54,.16),vec3(.71,.88,.22),r),g);
     vec2 v=fract(p.xz*3.4)-.5;
     float d=length(v)+.07*sin(6.*atan(v.y,v.x));
     if(d<.21&&g>.58)c=length(v)<.071?vec3(1.,.68,.06):vec3(1.,.995,.85);
   }
 }
 return c;
}
// Flores em camadas na borda das plataformas.
vec3 flowers(vec3 c,vec3 rd,float depth){
 if(!garden()&&state.w!=1.)return c;
 for(int i=0;i<6;i++){
   float j=float(i%3);
   float z=i<3?-8.13-.24*j:.12+.49*j;
   float t=(z-eye.z)/rd.z;
   if(t<=0.||t>depth+.002)continue;
   vec3 p=eye+rd*t;
   float x=abs(p.x);
   if(x>5.99||x<(i<3?2.44:3.71)+.21*sin(9.*p.x+j)||p.y<0.||p.y>.62)continue;
   float cell=floor(4.*p.x+j*.37);
   float h=hash(vec2(cell,j));
   float sway=.026*sin(state.y*2.+cell)*p.y;
   float u=fract(4.*p.x+j*.37)-.5+sway;
   float y=p.y-.15-.25*h;
   vec2 q=vec2(u*.25,y);
   float radius=length(q);
   vec3 leaf=mix(vec3(.17,.43,.13),vec3(.78,.94,.24),h*.43+j*.13+hash(floor(p.xy*65.))*.25);
   if(abs(u)<.028&&y<0.||y<-.093-.08*abs(u)+.041*sin(u*26.)){
     c=leaf;
   }
   if(radius<.055+.016*h+.018*cos(5.*atan(q.y,q.x)))c=radius<.022?vec3(1.,.56,.01):h<.42?vec3(1.,.86,.23):vec3(1.,1.,.95);
 }
 return c;
}
vec3 accents(vec3 c,vec3 rd,float t){
 if(state.z>.5&&ending==0.){
   vec3 q=eye-ghost;
   float b=dot(q-vec3(0,.93,0),rd);
   float d=length(q-vec3(0,.93,0)-rd*b);
   if(b<0.&&-b<t+1.)c+=mint*.23*exp(-d*2.);
 }
 if(state.w>=5.&&ending==0.&&abs(rd.y)>.0001){
   float k=(.09-eye.y)/rd.y;
   vec3 p=eye+k*rd;
   if(k>0.&&k<t+.025&&p.z< -2.){
    float d=length(p.xz-vec2(1.78*switches.y,-4.));
    float a=fract(state.y*.59);
    c+=vec3(.73,.34,1.)*(.51*exp(-d*1.6)+.76*exp(-abs(d-.53-a*1.3)*65.)*(1.-a));
   }
 }
 return c;
}
float shade(vec3 q,bool echo){
 vec2 sun=echo?gc(vec3(-.65,1.,-1.28)).xz:local(vec3(-.65,1.,-1.28)).xz;
 float shadow=0.;
 for(int i=0;i<16;i++){
  int j=i==0?0:i==4||i==10?0:i==8||i==14?1:i-1;
  vec3 u=echo?G[i]:J[i],w=echo?G[j]:J[j];
  vec2 a=u.xz+sun*(q.y-u.y),b=w.xz+sun*(q.y-w.y);
  vec2 v=b-a;
  float k=clamp(dot(q.xz-a,v)/max(.00001,dot(v,v)),0.,1.);
  float r=i==3?.185:i<3?.154:i==8||i==9||i==14||i==15?.074:.094;
  float blur=.013+.024*abs(q.y-u.y);
  shadow=max(shadow,1.-smoothstep(r-blur,r+blur,length(q.xz-a-v*k)));
 }
 return shadow;
}
vec3 surface(vec3 p,float m,vec3 rd){
 vec3 n=normalAt(p);
 float t=length(p-eye);
 float q=mod(floor(p.x/.88)+floor(p.z/.88),2.);
 if(m==5.)q=mod(floor(p.x/.525)+floor(p.z*2.),2.);
 vec3 c=mix(vec3(.816,.749,.714),vec3(1.,.938,.835),q);
 float sun=max(0.,dot(n,normalize(vec3(-.65,1.,-1.28))));
 if(n.y<.6)c=vec3(.84,.734,.718)*(.86+.12*n.x);
 if(m==2.)c=mix(vec3(.80,.718,.676),vec3(1.,.9,.77),max(n.y,0.));
 c*=mix(vec3(.80,.773,.84),vec3(1.11,1.056,1.03),sun);
 float ao=clamp(room(p+n*.32).x/.32,0.,1.);
 c*=.8+.2*ao;
 if(m==2.){
   c+=vec3(.46,.31,.16)*exp(-abs(p.x)*.82);
   c+=vec3(.16,.12,.075)*exp(-abs(sin(7.854*(p.z+9.)))*7.);
 }
 if(m==1.&&n.y<.5)c+=vec3(.154,.118,.065)*smoothstep(-4.,0.,p.y);
 if(m==3.){
  float d=gate(p);
  c=mix(vec3(.79,.66,.65),vec3(1.,.92,.79),.48+.44*n.y-.24*n.x);
  c+=vec3(.52,.41,.16)*exp(-abs(d-1.62)*21.);
  if(d<1.64)c=vec3(1.45,1.27,.93);
 }
 if(m==8.){
  c=vec3(.95,.84,.73)*(.81+.16*n.z);
  if(abs(abs(p.x)-4.42)<.033&&n.z>.5)c+=vec3(.44,.38,.19);
 }
 if(m==9.)c=mix(honey,mint,state.x)*(.95+.38*n.y+.22*n.x)+.23;
 if(m==4.){
  vec2 v=abs(p.xz-plate);
  float d=max(v.x,v.y);
  c=mix(vec3(.26,.66,.58),mint,.4+.23*sin(state.y*3.)+.32*state.x);
  if(abs(d-.694)<.021||abs(length(v)-.32)<.016)c=vec3(.94,1.,.95);
  if(d>.75)c*=.66;
 }
 if(m==6.||m==7.){
  bool key=m==6.;
  vec2 v=p.xz-(key?vec2(0.,1.55):vec2(switches.y*1.78,-4.));
  float d=max(abs(v.x),abs(v.y));
  float mark=key?abs(v.x)+abs(v.y):length(v)+.146*cos(5.*atan(v.x,v.y));
  float activePad=key?switches.z:switches.w;
  vec3 accent=key?vec3(1.,.58,.09):vec3(.57,.31,.97);
  c=mix(accent,mint,activePad)*(.91+.09*sin(state.y*4.));
  if(abs(d-.57)<.023||abs(mark-.36)<.045)c=vec3(1.);
  if(activePad>.5&&mark<.36)c+=.28;
 }
 if(m==5.){
  if(n.y<.5)c=mix(vec3(.47,.52,.49),state.w==3.?vec3(.97,.26,.12):mint,step(.035,fract(p.z))*step(-.134,p.y));
  else c+=mint*.19*exp(-18.*min(fract(p.z),1.-fract(p.z)));
 }
 c=groundLight(c,p,n,rd,m);
 if(n.y>.4){
  vec3 a=local(p-root);
  if(length(a.xz)<3.8)c*=1.-vec3(.49,.43,.31)*shade(a,false);
  if(state.z>.5&&length(p.xz-ghost.xz)<3.8)c*=1.-vec3(.28,.21,.15)*shade(gc(p-ghost),true);
  c*=1.-.29*exp(-12.*min(dot(a-J[6],a-J[6]),dot(a-J[12],a-J[12])));
  if(state.z>.5&&m==1.&&p.z>0.){
   for(int j=0;j<15;j++){
    float d=length(p.xz-trail[j]);
    c=mix(c,vec3(.39,.97,.74),1.-smoothstep(.042,.06,d));
   }
  }
  c+=vec3(.15,.24,.18)*exp(-1.9*length(plate-p.xz));
  c+=vec3(1.,.63,.215)*.54*exp(-abs(p.x)*1.6-abs(p.z+13.)*.37);
 }
 c=mix(c,garden()?vec3(.73,.93,1.):vec3(.42,.35,.481),smoothstep(0.,5.,-p.y)*.92);
 return mix(c,vec3(1.,.87,.795),.22*smoothstep(3.,25.,t));
}
void main(){
 vec2 uv=(2.*gl_FragCoord.xy-size)/size.y;
 vec3 f=normalize(aim-eye),right=normalize(cross(f,vec3(0,1,0)));
 vec3 rd=normalize(f*2.29+right*uv.x+cross(right,f)*uv.y);
 float t=.06;
 vec3 c=vec3(0.);
 bool hit=false;
 for(int i=0;i<100;i++){
  vec3 p=eye+t*rd;
  vec2 sampleWorld=room(p);
  if(sampleWorld.x<.002){
   c=surface(p,sampleWorld.y,rd);hit=true;break;
  }
  t+=sampleWorld.x;
  if(t>37.||p.y< -5.)break;
 }
 if(!hit){c=sky(rd);t=80.;}
 c=accents(c,rd,t);
 if(switches.w>.5&&abs(rd.y)>.002){
  float q=fract(state.y*.5);
  float h=(.2+.74*q-eye.y)/rd.y;
  vec3 p=eye+rd*h;
  float radius=length(p.xz-vec2(-.6*switches.y,-5.-2.6*q));
  if(h>0.&&h<t)c+=vec3(.69,.26,1.)*(exp(-abs(radius-1.15)*108.)+.34*exp(-abs(radius-1.15)*14.))*sin(3.14159*q);
 }
 float tg=(-12.92-eye.z)/rd.z;
 if(tg>0.&&tg<t+.09){
  vec3 s=eye+rd*tg;
  float ring=abs(gate(s)-1.6);
  if(s.y>1.02){
   c+=honey*(.39*exp(-ring*4.5)+.82*exp(-ring*36.));
   if(gate(s)<1.59)c=mix(c,vec3(1.,.91,.72),(ending>0.?.04:.17)+.08*state.x);
  }
 }

