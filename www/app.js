const $=id=>document.getElementById(id);
let chosen=[], results=[], selectedType='all', mode='quick';
const input=$('fileInput');
$('chooseBtn').addEventListener('click',()=>input.click());
input.addEventListener('change',e=>{chosen=[...e.target.files];results=[];render();});
document.querySelectorAll('.category').forEach(btn=>btn.addEventListener('click',()=>{
 document.querySelectorAll('.category').forEach(x=>x.classList.remove('active'));btn.classList.add('active');selectedType=btn.dataset.type;render();
}));
document.querySelectorAll('.mode').forEach(btn=>btn.addEventListener('click',()=>{
 document.querySelectorAll('.mode').forEach(x=>x.classList.remove('selected'));btn.classList.add('selected');mode=btn.dataset.mode;
}));
$('themeBtn').addEventListener('click',()=>document.body.classList.toggle('dark'));
function kind(f){
 const n=f.name.toLowerCase(), ext=n.includes('.')?n.split('.').pop():'';
 if(f.type.startsWith('image/')||['jpg','jpeg','png','webp','gif','heic'].includes(ext))return 'image';
 if(f.type.startsWith('video/')||['mp4','mov','mkv','avi','3gp'].includes(ext))return 'video';
 if(f.type.startsWith('audio/')||['mp3','wav','m4a','aac','ogg','flac'].includes(ext))return 'audio';
 if(['pdf','doc','docx','txt','rtf','xls','xlsx','ppt','pptx'].includes(ext))return 'document';
 if(['zip','rar','7z','tar','gz'].includes(ext))return 'archive';
 if(ext==='apk')return 'apk';
 return 'other';
}
const labels={image:'Photo',video:'Video',audio:'Audio',document:'Document',archive:'Archive',apk:'APK',other:'File'};
const symbols={image:'▧',video:'▷',audio:'♫',document:'▤',archive:'▣',apk:'⬡',other:'◫'};
function filtered(){return results.filter(f=>selectedType==='all'||(selectedType==='whatsapp'?/whatsapp/i.test(f.name):kind(f)===selectedType));}
function render(){
 const list=$('fileList'),arr=filtered();list.innerHTML='';$('empty').hidden=arr.length>0;$('resultCount').textContent=arr.length;
 arr.forEach((f,i)=>{
  const row=document.createElement('div');row.className='file-row';
  const cb=document.createElement('input');cb.type='checkbox';cb.checked=!!f.selected;cb.setAttribute('aria-label','Select '+f.name);cb.addEventListener('change',()=>{f.selected=cb.checked;updateSelection()});
  const sym=document.createElement('div');sym.className='file-symbol';sym.textContent=symbols[kind(f)];
  const meta=document.createElement('div');meta.className='file-meta';const b=document.createElement('b');b.textContent=f.name;const sm=document.createElement('small');sm.textContent=labels[kind(f)]+' · '+formatSize(f.size);meta.append(b,sm);
  const preview=document.createElement('button');preview.className='preview';preview.textContent='Preview';preview.addEventListener('click',()=>previewFile(f));
  row.append(cb,sym,meta,preview);list.append(row);
 });updateSelection();
}
function formatSize(n){if(n<1024)return n+' B';if(n<1048576)return (n/1024).toFixed(1)+' KB';return (n/1048576).toFixed(1)+' MB'}
function updateSelection(){const n=results.filter(f=>f.selected&&filtered().includes(f)).length;$('selectedCount').textContent=n+' selected';$('restoreBar').hidden=n===0}
$('selectAll').addEventListener('click',()=>{const arr=filtered(),all=arr.every(f=>f.selected);arr.forEach(f=>f.selected=!all);render()});
$('scanBtn').addEventListener('click',()=>{
 if(!chosen.length){input.click();return}
 $('progressWrap').hidden=false;$('scanBtn').disabled=true;let p=0;
 const timer=setInterval(()=>{p+=mode==='quick'?25:12;$('progressBar').style.width=Math.min(p,100)+'%';$('progressPct').textContent=Math.min(p,100)+'%';$('progressText').textContent=p>=100?'Scan complete':'Inspecting selected files…';
 if(p>=100){clearInterval(timer);results=chosen.map(f=>({file:f,name:f.name,size:f.size,type:f.type,selected:false}));$('scanBtn').disabled=false;render()}
 },mode==='quick'?140:260);
});
function previewFile(item){
 const f=item.file;if(!f){alert('Preview unavailable.');return}
 if(f.type.startsWith('image/')){const url=URL.createObjectURL(f);const w=window.open();if(w){w.document.write('<title>Preview</title><img style="max-width:100%;height:auto" src="'+url+'">');w.document.close()}else alert('Allow pop-ups to preview this image.')}
 else alert('File: '+f.name+'\nSize: '+formatSize(f.size)+'\nType: '+(f.type||'Unknown'));
}
$('restoreBtn').addEventListener('click',()=>{
 const picked=results.filter(f=>f.selected&&filtered().includes(f));
 picked.forEach(f=>{const a=document.createElement('a');a.href=URL.createObjectURL(f.file);a.download=f.name;document.body.appendChild(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(a.href),3000);f.selected=false});
 updateSelection();alert(picked.length+' selected file(s) exported to your device downloads. This is an export of selected accessible files, not recovery of permanently deleted data.');
});
