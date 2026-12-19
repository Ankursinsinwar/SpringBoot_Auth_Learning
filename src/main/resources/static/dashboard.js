const role=document.body.dataset.role;
const target='/'+role.toLowerCase()+'/dashboard';
fetch(target,{credentials:'same-origin'}).then(r=>{if(!r.ok)throw Error('Not authorized');return r.text()}).then(t=>{document.getElementById('welcome').textContent=t}).catch(()=>{location.replace('/login.html')});