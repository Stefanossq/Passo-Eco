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
 float pad=box(p-vec3(plate.x,.035,plate.y),vec3(.78,.04,.78));
 if(pad<dist){dist=pad;mat=4.;}
 if(p.z<2.&&p.z> -10.){
  for(int j=0;j<8;j++){
  float i=float(j);
  float u=smoothstep(i*.09,i*.09+.25,state.x);
  float off=state.w>2.5?(i<3.?-.62:i<6.?.62:0.):0.;
  bool gap=state.w==2.&&i==4.||state.w==3.&&(i==2.||i==5.);
  float tile=box(p-vec3(off,-.101-4.8*(1.-u),-i-.5),vec3(1.05,.103,.484));
  if(!gap&&u>.001&&tile<dist){dist=tile;mat=5.;}
  }
 }
 return vec2(dist,mat);
}
vec3 normalAt(vec3 p){
 vec2 a=vec2(.004,0.);
 return normalize(vec3(room(p+a.xyy).x-room(p-a.xyy).x,room(p+a.yxy).x-room(p-a.yxy).x,room(p+a.yyx).x-room(p-a.yyx).x));
}
vec3 sky(vec3 rd){
 float sun=max(0.,dot(rd,normalize(vec3(-.21,.135,-1.))));
 vec3 col=mix(vec3(1.,.874,.828),vec3(.535,.707,.99),smoothstep(-.07,.215,rd.y));
 col+=vec3(.09,.054,.011)*pow(sun,18.)+vec3(.52,.31,.14)*pow(sun,460.);
 float t=9.;
 for(int i=0;i<65;i++){
  vec3 p=eye+rd*t;
  float h=p.y+5.4-smoothstep(14.,38.,length(p.xz))*(5.3+1.54*sin(.29*p.x+sin(.31*p.z))+1.14*cos(.38*p.z+.2*p.x)+.75*sin(.55*p.x+.19*p.z));
  if(h<.02){
   float q=mod(floor(p.x/1.2)+floor(p.z/1.2),2.);
   vec3 sand=mix(vec3(.72,.636,.655),vec3(1.,.902,.774),.46+.37*cos(.33*p.x)+.16*q);
   return mix(sand,col,smoothstep(13.,69.,t)*.9);
  }
  t+=.43*h;if(t>75.||p.y>10.)break;
 }
 return col;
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
 if(m==4.){
  vec2 v=abs(p.xz-plate);
  float d=max(v.x,v.y);
  c=mix(vec3(.26,.66,.58),mint,.4+.23*sin(state.y*3.)+.32*state.x);
  if(abs(d-.694)<.021||abs(length(v)-.32)<.016)c=vec3(.94,1.,.95);
  if(d>.75)c*=.66;
 }
 if(m==5.){
  if(n.y<.5)c=mix(vec3(.47,.52,.49),mint,step(.035,fract(p.z))*step(-.134,p.y));
  else c+=mint*.19*exp(-18.*min(fract(p.z),1.-fract(p.z)));
 }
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
 c=mix(c,vec3(.42,.35,.481),smoothstep(0.,5.,-p.y)*.92);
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
 float tg=(-12.92-eye.z)/rd.z;
 if(tg>0.&&tg<t+.09){
  vec3 s=eye+rd*tg;
  float ring=abs(gate(s)-1.6);
  if(s.y>1.02){
   c+=honey*(.39*exp(-ring*4.5)+.82*exp(-ring*36.));
   if(gate(s)<1.59)c=mix(c,vec3(1.,.91,.72),.21+.17*state.x);
  }
 }

