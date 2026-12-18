#version 330 core
uniform vec2 size;
uniform vec3 eye,aim,root;
uniform vec2 dir;
uniform vec3 J[16];
out vec4 pixel;
vec3 local(vec3 p){return vec3(dot(p.xz,dir),p.y,dot(p.xz,vec2(dir.y,-dir.x)));}
float fuse(float a,float b,float k){
 float h=max(k-abs(a-b),0.)/k;
 return min(a,b)-h*h*k*.25;
}
float bone(vec3 p,vec3 a,vec3 b,float r,float s){
 vec3 v=b-a,w=p-a;
 float q=clamp(dot(w,v)/dot(v,v),0.,1.);
 return length(w-v*q)-mix(r,s,q);
}
float egg(vec3 p,vec3 r){return (length(p/r)-1.)*min(r.x,min(r.y,r.z));}
float limb(vec3 p,int i,float side,float d){
 vec3 shoulder=J[1]+vec3(side*.176,0.,0.);
 float arm=bone(p,shoulder,J[i+4],.078,.053);
 arm=fuse(arm,bone(p,J[i+4],J[i+5],.061,.043),.026);
 arm=fuse(arm,egg(p-J[i+5],vec3(.07,.078,.073)),.017);
 float leg=bone(p,J[i],J[i+1],.117,.075);
 leg=fuse(leg,bone(p,J[i+1],J[i+2],.084,.049),.025);
 leg=fuse(leg,bone(p,J[i+2],J[i+3],.077,.061),.045);
 return fuse(fuse(d,leg,.052),arm,.037);
}
float model(vec3 p){
 vec3 mid=mix(J[0],J[1],.47);
 float d=bone(p,J[0],mid,.15,.117);
 d=fuse(d,egg(p-J[0],vec3(.198,.142,.155)),.05);
 d=fuse(d,bone(p,mid,J[1],.119,.144),.035);
 d=fuse(d,egg(p-J[1],vec3(.206,.103,.134)),.051);
 d=fuse(d,bone(p,J[1],J[2],.088,.074),.034);
 float head=egg(p-J[3],vec3(.175,.208,.19));
 head=fuse(head,egg(p-J[3]-vec3(0,-.098,.063),vec3(.138,.136,.147)),.035);
 head=fuse(head,length(p-J[3]-vec3(0,-.064,.205))-.024,.016);
 d=fuse(d,head,.025);
 return limb(p,10,-1.,limb(p,4,1.,d));
}
uniform vec3 G[16],ghost;uniform vec2 gdir,plate;uniform vec4 state;
vec3 gc(vec3 p){return vec3(dot(p.xz,gdir),p.y,dot(p.xz,vec2(gdir.y,-gdir.x)));}
float glimb(vec3 p,int i,float side,float d){
 vec3 shoulder=G[1]+vec3(side*.176,0.,0.);
 float arm=bone(p,shoulder,G[i+4],.078,.053);
 arm=fuse(arm,bone(p,G[i+4],G[i+5],.061,.043),.026);
 arm=fuse(arm,egg(p-G[i+5],vec3(.07,.078,.073)),.017);
 float leg=bone(p,G[i],G[i+1],.117,.075);
 leg=fuse(leg,bone(p,G[i+1],G[i+2],.084,.049),.025);
 leg=fuse(leg,bone(p,G[i+2],G[i+3],.077,.061),.045);
 return fuse(fuse(d,leg,.052),arm,.037);
}
float ghostModel(vec3 p){
 vec3 mid=mix(G[0],G[1],.47);
 float d=bone(p,G[0],mid,.15,.117);
 d=fuse(d,egg(p-G[0],vec3(.198,.142,.155)),.05);
 d=fuse(d,bone(p,mid,G[1],.119,.144),.035);
 d=fuse(d,egg(p-G[1],vec3(.206,.103,.134)),.051);
 d=fuse(d,bone(p,G[1],G[2],.088,.074),.034);
 float head=egg(p-G[3],vec3(.175,.208,.19));
 head=fuse(head,egg(p-G[3]-vec3(0,-.098,.063),vec3(.138,.136,.147)),.035);
 head=fuse(head,length(p-G[3]-vec3(0,-.064,.205))-.024,.016);
 d=fuse(d,head,.025);
 return glimb(p,10,-1.,glimb(p,4,1.,d));
}

// WORLD
 vec3 ro=local(eye-root),r=local(rd);
 vec3 s=ro-vec3(0,.95,0);
 float b=dot(r,s),disc=b*b-dot(s,s)+1.32;
 if(disc>0.){
  float k=max(.01,-b-sqrt(disc)),best=10.;
  for(int i=0;i<78&&k<min(t,-b+sqrt(disc));i++){
   vec3 p=ro+r*k;
   float d=model(p);
   best=min(best,d);
   if(d<.0013){
    vec2 h=vec2(.002,0.);
    vec3 n=normalize(vec3(model(p+h.xyy)-model(p-h.xyy),model(p+h.yxy)-model(p-h.yxy),model(p+h.yyx)-model(p-h.yyx)));
    float l=dot(n,local(normalize(vec3(.49,1.,.38))));
    c=mix(vec3(.48,.50,.65),vec3(.745,.756,.893),smoothstep(-.22,-.17,l));
    c+=vec3(.076,.068,.047)*smoothstep(.65,.91,l);
    float rim=pow(1.-max(0.,dot(-r,n)),2.);
    c+=vec3(.38,.26,.19)*rim;
    if(state.w==2.)c=c*vec3(.77,.8,1.)+rim*vec3(.45,.6,.8);
    c=mix(vec3(.19,.18,.26),c,smoothstep(.055,.23,-dot(r,n)));
    t=k;best=1.;break;
   }
   k+=d*.83;
  }
  c=mix(vec3(.19,.18,.26),c,smoothstep(.007,.013,best));
 }
if(state.z>.5){
 vec3 ro=gc(eye-ghost),r=gc(rd);
 vec3 s=ro-vec3(0,.95,0);
 float b=dot(r,s),disc=b*b-dot(s,s)+1.32;
 if(disc>0.){
  float k=max(.01,-b-sqrt(disc)),best=10.;
  for(int i=0;i<78&&k<min(t,-b+sqrt(disc));i++){
   vec3 p=ro+r*k;
   float d=ghostModel(p);
   best=min(best,d);
   if(d<.0013){
    float edge=clamp(best*170.,0.,1.);
    float stripe=.5+.5*sin(p.y*182.-state.y*6.);
    c=mix(c,vec3(.096,.91,.61),.75+.12*stripe);
    vec2 ep=vec2(.003,0.);
    vec3 gn=normalize(vec3(ghostModel(p+ep.xyy)-d,ghostModel(p+ep.yxy)-d,ghostModel(p+ep.yyx)-d));
    c+=vec3(.5,.16,.33)*pow(1.-clamp(-dot(gn,r),0.,1.),2.);
    c+=vec3(.14,.081,.13)*smoothstep(0.,1.9,p.y);
    best=1.;break;
   }
   k+=d*.83;
  }
  c=mix(vec3(.83,1.,.89),c,smoothstep(.01,.021,best));
 }
}
 if(ending>0.){
   float q=smoothstep(.25,1.7,ending);
   float light=abs(uv.y-.02-.043*sin(uv.x*17.+state.y*3.));
   c+=mint*q*exp(-light*85.)*(1.-smoothstep(.02,.32,abs(uv.x)));
   c=mix(c,vec3(1.,.93,.83),1.-smoothstep(0.,.48,ending));
 }
 if(ending==0.)c=flowers(c,rd,t);
 c*=1.-.031*dot(uv,uv);pixel=vec4(c,1);}
