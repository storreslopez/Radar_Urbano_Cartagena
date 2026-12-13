// Santiago Torres, Estiben Yesid, Jeishler Yepes
'use strict';
const $=s=>document.querySelector(s), $$=s=>[...document.querySelectorAll(s)];
const db=JSON.parse($('#content').textContent), {pages,groups,states,diagrams,screens}=db;
const icons={
 home:'M3 10 12 3l9 7v11h-6v-7H9v7H3Z',
 search:'M16 16l5 5M18 10a8 8 0 1 0-16 0 8 8 0 1 0 16 0',
 book:'M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14',
 layers:'m2 7 10-5 10 5-10 5ZM2 12l10 5 10-5M2 17l10 5 10-5',
 map:'M3 5l6-2 6 2 6-2v16l-6 2-6-2-6 2ZM9 3v16m6-14v16',
 arrow:'M4 12h16m-6-6 6 6-6 6',right:'m9 6 6 6-6 6',
 code:'m7 7-5 5 5 5m10-10 5 5-5 5M14 4l-4 16',
 grid:'M3 3h7v7H3ZM14 3h7v7h-7ZM3 14h7v7H3ZM14 14h7v7h-7Z',
 close:'M5 5l14 14M19 5 5 19',sun:'M17 12a5 5 0 1 1-10 0 5 5 0 1 1 10 0M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M5 19l1.5-1.5m11-11L19 5',
 moon:'M20.9 14a9.1 9.1 0 1 1-11-11A8.7 8.7 0 0 0 20.9 14Z',
 menu:'M3 6h18M3 12h18M3 18h18',plus:'M12 4v16M4 12h16',minus:'M4 12h16',
 git:'M6 10v6m0-7a3 3 0 1 0 0-6 3 3 0 0 0 0 6Zm0 12a3 3 0 1 0 0-6 3 3 0 0 0 0 6Zm12-12a3 3 0 1 0 0-6 3 3 0 0 0 0 6Zm0 0c0 7-9 3-9 9',
 download:'M5 17v4h14v-4M12 3v13m-5-5 5 5 5-5',
 dial:'M3 18a10 10 0 1 1 18 0H3Zm9-4 5-6M6 12h1m5-6v1',
 steps:'M6 8v8m4 2h5m4-3V9M6 8a3 3 0 1 0 0-6 3 3 0 1 0 0 6M6 22a3 3 0 1 0 0-6 3 3 0 1 0 0 6M19 9a3 3 0 1 0 0-6 3 3 0 1 0 0 6'
};
function icon(k,n=20){return '<svg aria-hidden="true" width="'+n+'" height="'+n+'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="'+icons[k]+'"/></svg>'}
const hydrate=()=>$$('[data-icon]').forEach(el=>el.innerHTML=icon(el.dataset.icon));
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const main=$('main'), home=$('#landing'), order=groups.flatMap(g=>g[1]);
const jump=(key,text,cls='')=>'<a class="'+cls+'" href="#'+key+'">'+text+'</a>';
const nav=$('nav');
nav.innerHTML=jump('inicio',icon('home')+'Inicio','home')+groups.map(([title,keys],n)=>
 '<details '+(n===0||n===2?'open':'')+'><summary>'+icon(['book','map','code','grid','layers'][n],18)+title+icon('right',15)+'</summary>'+
 keys.map(k=>jump(k,esc(pages[k].label))).join('')+'</details>').join('');
function menu(open){document.body.classList.toggle('open',open);$('#menu').setAttribute('aria-expanded',String(open))}
$('#menu').onclick=()=>menu(!document.body.classList.contains('open'));
$('#shade').onclick=()=>menu(false);
function theme(dark){
 document.documentElement.classList.toggle('dark',dark);
 $('#theme').innerHTML=icon(dark?'sun':'moon');$('#theme').title=dark?'Tema claro':'Tema oscuro';
}
let initial=false;
try{initial=localStorage.rucTema==='oscuro'}catch{}
theme(initial);
$('#theme').onclick=()=>{theme(!document.documentElement.classList.contains('dark'));try{localStorage.rucTema=document.documentElement.classList.contains('dark')?'oscuro':'claro'}catch{}};
function landing(){
 $('.wrap').append(home.content.cloneNode(true));
 const paths=[
 ['12','download','Instalación','Prepara Java 21 y ejecuta la aplicación en tu equipo.'],
 ['05','map','Mapa y ubicación','Explora el mapa y carga recorridos GPS de ejemplo.'],
 ['uml','layers','Diagramas UML','Consulta las clases, las secuencias y la base de datos.']
 ];
 $('#paths').innerHTML=paths.map(([id,ic,title,copy])=>jump(id,'<div class="row"><i>'+icon(ic,23)+'</i>'+icon('arrow',19)+'</div><b>'+title+'</b><p>'+copy+'</p>','tile')).join('');
 $('#labs').innerHTML=[['PRIORIDAD','dial','Calculadora de prioridad','Revisa cómo se obtienen los 90 puntos del caso 15.'],['estados','steps','Ciclo de un reporte','Verifica, asigna y resuelve un incidente de prueba.']].map(([key,ic,title,desc])=>jump(key,'<i>'+icon(ic,24)+'</i><span><b>'+title+'</b><small>'+desc+'</small></span>'+icon('right',19),'lab')).join('');
}
const chartNames=['Clases','Modelo de dominio','Fuentes de ubicación','Mapa','Repositorios','Casos de uso','Cambio de estado','Exportación','Prioridad','Registro','Estados','Componentes','Despliegue','Modelo de datos'];
const urls=Object.keys(diagrams), chartName=k=>k.slice(0,2)+' · '+chartNames[urls.indexOf(k)];
function charts(el,keys){
 const current=keys.includes(location.hash.split('/')[1])?location.hash.split('/')[1]:keys[0];
 el.innerHTML='<div class="tabs">'+keys.map(k=>'<button data-chart="'+k+'" aria-pressed="'+(current===k)+'">'+chartName(k)+'</button>').join('')+'</div><button class="viewer" data-image="'+current+'"><img src="'+diagrams[current]+'" alt="'+chartName(current)+'"><span>'+chartName(current)+' · Ampliar</span></button>';
 el.querySelectorAll('[data-chart]').forEach(btn=>btn.onclick=()=>{location.hash=location.hash.split('/')[0]+'/'+btn.dataset.chart});
}
const zoom=$('#zoom'),large=$('#large'),pan=$('#pan');
let factor=1,drag;
function resize(r=1){
 factor=Math.max(.3,Math.min(12,r));
 const w=large.naturalWidth,h=large.naturalHeight;
 if(w)large.style.width=Math.round(Math.min(pan.clientWidth-24,(pan.clientHeight-24)*w/h)*factor)+'px';
}
$('#fit').onclick=()=>resize();
$('#less').onclick=()=>resize(factor/1.4);$('#more').onclick=()=>resize(factor*1.4);
pan.onpointerdown=e=>{if(e.pointerType!=='mouse')return;drag=[e.clientX+pan.scrollLeft,e.clientY+pan.scrollTop];pan.setPointerCapture(e.pointerId)};
pan.onpointermove=e=>{if(drag)pan.scrollTo(drag[0]-e.clientX,drag[1]-e.clientY)};
pan.onlostpointercapture=()=>drag=null;
window.addEventListener('resize',()=>{if(zoom.open)resize(factor)});
const shots={city:'Mapa de Cartagena',type0:'Formulario de registro',list:'Lista de reportes',stats:'Estadísticas'};
function images(){
 $$('[data-image]').forEach(btn=>btn.onclick=()=>{
   const k=btn.dataset.image,url=diagrams[k]||screens[k];
   $('#name').textContent=large.alt=shots[k]||chartName(k);
   $('#save').download=k+(diagrams[k]?'.svg':'.webp');$('#save').href=url;
   large.onload=()=>{resize();pan.scrollTo(0,0)};zoom.showModal();large.src=url;
 });
}
function calculator(box){
 box.innerHTML='<p>Prueba el caso '+db.case.id+' de '+esc(db.case.barrio)+' con los valores predeterminados. Cambia un factor para ver cómo afecta el resultado de un reporte abierto.</p><form class="sim">'+
 '<section class="pane"><label>Tipo de incidente<select id="kind"><option>Basurero</option><option>Inundación</option><option>Daño vial</option></select></label>'+
 [['Severidad',1,5,db.case.severidad],['Días abierto',0,30,24],['Vecinos activos',0,10,1]].map(([s,min,max,v],i)=>'<label>'+s+'<output></output><input type="range" min="'+min+'" max="'+max+'" value="'+v+'"></label>').join('')+
 '<label><input type="checkbox" checked id="risk"> <span></span></label><button class="soft" type="reset">Restablecer el caso</button></section><div class="pane score" aria-live="polite"></div></form>';
 const form=$('.sim');
 function calc(){
   const [s,d,c]=$$('.sim input[type=range]').map(el=>{el.previousElementSibling.value=el.value;return +el.value});
   $('#risk + span').textContent=['Quema o cercanía al agua','Vía bloqueada o agua de 30 cm o más','Vía principal con riesgo de accidente'][$('#kind').selectedIndex];
   const vals=[s*12,Math.min(15,d),Math.min(15,5*c),$('#risk').checked?10:0],n=vals.reduce((a,b)=>a+b);
   $('.score').innerHTML='<strong>'+n+'</strong> / 100<h3>Prioridad '+(n>=80?'crítica':n>=60?'alta':n>=35?'media':'baja')+'</h3>'+
     vals.map((v,i)=>'<p>'+['Severidad','Antigüedad','Recurrencia','Riesgo específico'][i]+'<b>+'+v+'</b></p>').join('')+'<br>El nivel crítico comienza en 80 puntos.';
 }
 form.oninput=calc;form.onreset=()=>setTimeout(calc,0);calc();
}
function stateFlow(box){
 const labels={NUEVO:'Nuevo',VERIFICADO:'Verificado',EN_GESTION:'En gestión',RESUELTO:'Resuelto',DESCARTADO:'Descartado'};
 let log=['NUEVO'], notes=[''];
 function redraw(){
  const last=log.at(-1);
  box.innerHTML='<div class="pane"><small>Estado actual</small><h2>'+labels[last]+'</h2><div class="links">'+states[last].map(k=>'<button class="soft" data-state="'+k+'">Pasar a '+labels[k]+'</button>').join('')+'</div><div id="request"></div><h3>Historial</h3><ol>'+log.map((item,n)=>'<li>'+labels[item]+(notes[n]?' · '+esc(notes[n]):'')+'</li>').join('')+'</ol><button class="soft" id="again">Reiniciar</button></div>';
  $('#again').onclick=()=>{log=['NUEVO'];notes=[''];redraw()};
  $$('[data-state]').forEach(b=>b.onclick=()=>{
    const k=b.dataset.state, area=k==='EN_GESTION',note=last==='RESUELTO'||k==='DESCARTADO';
    function apply(){notes.push([area?$('.req select').value:'',note?$('.req input').value.trim():''].filter(Boolean).join(' · '));log.push(k);redraw()}
    if(!area&&!note)return apply();
    $('#request').innerHTML='<form class="req">'+(area?'<label>Área responsable<select required><option value="">Selecciona un área</option><option>Aseo</option><option>Gestión del riesgo</option><option>Obras e infraestructura</option><option>Otra</option></select></label>':'')+(note?'<label>Motivo obligatorio<input required maxlength="150" pattern=".*[^ ]+.*"></label>':'')+'<button class="soft">Confirmar cambio</button></form>';
    $('.req').onsubmit=e=>{e.preventDefault();apply()};
  });
 }
 redraw();
}
const related={'01':['U3-casos'],'03':['U6-componentes','U7-despliegue'],'04':['U2-dominio','U8-entidad'],'05':['U2-mapa','U2-location'],'10':['U1-clases','U2-repository'],estados:['U5-estados','U4-estado'],'06':['U4-exportar']};
function render(){
 $$('dialog[open]').forEach(d=>d.close());
 const [raw,sub]=location.hash.slice(1).split('/');
 const k=Object.hasOwn(pages,raw)?raw:'inicio', p=pages[k];
 menu(false);
 $$('nav a').forEach(a=>{const active=a.hash==='#'+k;a.classList.toggle('active',active);if(active){a.setAttribute('aria-current','page');if(a.closest('details'))a.closest('details').open=true}else a.removeAttribute('aria-current')});
 const selected=$('nav .active');
 if(selected&&(selected.getBoundingClientRect().top<72||selected.getBoundingClientRect().bottom>innerHeight))selected.scrollIntoView({block:'center'});
 const prev=main.dataset.key;main.dataset.key=k;
 main.innerHTML='<div class="wrap'+(p?' read':'')+'"></div>';
 const wrap=$('.wrap');
 document.title=(p?p.title:'Documentación')+' · Radar Urbano Cartagena';
 if(!p)landing();
 else{
  wrap.innerHTML='<div class="trail">'+jump('inicio','Inicio')+icon('right',16)+esc(p.group)+'</div><h1>'+esc(p.title)+'</h1><section class="article">'+p.html+'</section><section class="interactive"></section>';
  const box=$('.interactive');
  if(k==='PRIORIDAD')calculator(box);
  if(k==='estados')stateFlow(box);
  if(k==='11'||k==='14'){
   box.innerHTML='<h2>La aplicación en uso</h2><p>Capturas de una sesión con datos simulados. Selecciona una imagen para ampliarla.</p><div class="gallery">'+Object.keys(screens).map(s=>'<button data-image="'+s+'"><img src="'+screens[s]+'" alt="'+shots[s]+'"><b>'+shots[s]+'</b></button>').join('')+'</div>';
  }
  if(k==='12')box.innerHTML='<h2>Desde el código fuente</h2><pre><code>mvn clean verify\njava -jar target/radar.jar</code></pre>';
  if(k==='uml'||related[k]){
    const div=document.createElement('div');box.append(div);charts(div,related[k]||urls);
  }
  if(k==='REFERENCIAS'||k==='02'){
    const field=document.createElement('input');field.placeholder='Filtrar filas…';field.ariaLabel='Filtrar filas';field.className='filter';
    $('.scroll').before(field);field.oninput=()=>$$('tbody tr').forEach(r=>r.hidden=!normal(r.innerText||r.textContent).includes(normal(field.value)));
  }
  if(k==='COBERTURA')$$('tbody tr td:last-child').forEach(c=>{c.style.background='linear-gradient(to right,var(--pale) '+parseFloat(c.textContent)+'%,transparent 0)'});
  if(k==='13'){
    const h=$$('.article h2');h.forEach((el,j)=>{if(!j)return;const d=document.createElement('details'),s=document.createElement('summary');s.textContent=el.textContent;d.append(s);el.before(d);while(el.nextElementSibling&&el.nextElementSibling.tagName!=='H2')d.append(el.nextElementSibling);el.remove()});
  }
  $$('pre').forEach(block=>{
    const b=document.createElement('button');b.textContent='Copiar';block.prepend(b);b.onclick=async()=>{try{await navigator.clipboard.writeText(block.querySelector('code').textContent);b.textContent='Copiado'}catch{getSelection().selectAllChildren(block.querySelector('code'));b.textContent='Usa Ctrl + C'}};
  });
  images();
  const n=order.indexOf(k);
  const adjacent=(id,txt)=>id?jump(id,'<small>'+txt+'</small>'+esc(pages[id].label)):'<span></span>';
  wrap.insertAdjacentHTML('beforeend','<div class="pager">'+adjacent(order[n-1],'← Anterior')+adjacent(order[n+1],'Siguiente →')+'</div>');
 }
 wrap.insertAdjacentHTML('beforeend','<footer><span>Universidad de Cartagena · POO 2026-2</span><span>'+esc(db.authors)+'</span></footer>');
 hydrate();
 if(k===prev&&sub){const btn=$('[aria-pressed=true]');if(btn)btn.focus({preventScroll:true})}
 else{window.scrollTo(0,0);main.focus({preventScroll:true})}
}
const normal=s=>s.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'');
const finder=$('#finder'),query=$('#query');
const index=order.map(key=>{
 const temp=document.createElement('div');temp.innerHTML=pages[key].html;
 const text=temp.textContent.replace(/\s+/g,' ').trim();
 return {key,title:normal(pages[key].title+' '+pages[key].label),text,body:normal(text+(key==='uml'?chartNames.join(' '):''))};
});
function results(){
 const terms=normal(query.value.trim()).split(/\s+/);
 let matches=index.filter(d=>terms.every(w=>d.title.includes(w)||d.body.includes(w)));
 matches.sort((a,b)=>Number(b.title.includes(terms[0]))-Number(a.title.includes(terms[0])));
 $('#results').innerHTML=matches.map(({key,body,text})=>{
  const offset=Math.max(0,body.indexOf(terms[0])-35);
  return jump(key,'<b>'+esc(pages[key].title)+'</b><small>'+(offset?'…':'')+esc(text.slice(offset,offset+120))+(text.length>offset+120?'…':'')+'</small>');
 }).join('')||'<p>No encontramos ese término. Prueba con «mapa» o «prioridad».</p>';
 $('#results').scrollTop=0;
}
function search(){menu(false);query.value='';results();finder.showModal();query.focus()}
$('#buscar').onclick=search;query.oninput=results;
$$('dialog').forEach(d=>d.onclick=e=>{if(e.target.closest('[data-close],a')||e.target===d)d.close()});
document.addEventListener('click',e=>{if(e.target.closest('nav a,.brand'))menu(false)});
document.addEventListener('keydown',e=>{
 if(e.key==='Escape'){e.preventDefault();menu(false);if(zoom.open)zoom.close();if(finder.open)finder.close()}
 if((e.ctrlKey||e.metaKey)&&e.key.toLowerCase()==='k'){e.preventDefault();if(!zoom.open&&!finder.open)search()}
 if(!finder.open)return;
 const chosen=document.activeElement;
 if(e.key==='Enter'&&chosen===query){e.preventDefault();$('#results a')?.click()}
 if(['ArrowUp','ArrowDown'].includes(e.key)){
   e.preventDefault();const items=[query,...$$('#results a')];items[(items.indexOf(chosen)+(e.key==='ArrowUp'?-1:1)+items.length)%items.length].focus()
 }
});
$('.skip').onclick=e=>{e.preventDefault();main.focus()};
window.addEventListener('hashchange',render);render();
