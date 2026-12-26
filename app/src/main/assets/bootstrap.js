'use strict';
const http=require('http'),fs=require('fs'),path=require('path'),{pathToFileURL}=require('url');
const root=process.argv[2]||process.cwd(), bots=path.join(root,'bots'), registry=new Map();
function reply(res,code,obj){res.writeHead(code,{'content-type':'application/json'});res.end(JSON.stringify(obj));}
async function load(id){
 const dir=path.join(bots,id), pkg=JSON.parse(fs.readFileSync(path.join(dir,'package.json'),'utf8'));
 const entry=path.resolve(dir,pkg.main||'index.js');
 if(!entry.startsWith(path.resolve(dir)+path.sep)||!fs.existsSync(entry)) throw Error('Entry bot tidak valid');
 const mod=await import(pathToFileURL(entry).href), api=mod.default||mod;
 registry.set(id,{id,api,state:'loaded',entry}); return registry.get(id);
}
http.createServer(async(req,res)=>{
 try {
  if(req.method==='GET'&&req.url==='/health') return reply(res,200,{ok:true,node:process.version,bots:[...registry.keys()]});
  if(req.method==='GET'&&req.url==='/bots') return reply(res,200,[...registry.values()].map(({id,state,entry})=>({id,state,entry})));
  const m=req.url.match(/^\/bots\/([\w-]+)\/(load|start|stop)$/);
  if(req.method==='POST'&&m){
   const [,id,action]=m; let b=registry.get(id);
   if(action==='load') b=await load(id);
   if(!b) return reply(res,404,{error:'Bot belum dimuat'});
   if(action==='start'){if(typeof b.api.start!=='function') return reply(res,400,{error:'Bot wajib export start()'}); await b.api.start(); b.state='running';}
   if(action==='stop'){if(typeof b.api.stop!=='function') return reply(res,400,{error:'Bot wajib export stop()'}); await b.api.stop(); b.state='stopped';}
   return reply(res,200,{ok:true,id,state:b.state});
  }
  reply(res,404,{error:'Not found'});
 } catch(e){reply(res,500,{error:String(e.stack||e)});}
}).listen(39871,'127.0.0.1');
