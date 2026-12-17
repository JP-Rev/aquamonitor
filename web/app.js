const SUPABASE_URL = "https://rtscwxznldtbwxrfzghf.supabase.co";
const SUPABASE_KEY = "sb_publishable_K7AoIAUcob73yLAyT9J5fQ_k_KNLJ8f";
const REST = `${SUPABASE_URL}/rest/v1`;

const productsSeed = [
  ["cloro_granulado","Cloro Granulado Rápido","Desinfección diaria y recuperación","SANITIZER","GRAMS",15,.5,"2 a 3 veces por semana","Cada 15 días",5000,true,false,"Disolver previamente en un balde con agua y repartir por los bordes al atardecer."],
  ["pastillas_cloro","Pastillas Triple Acción","Cloro lento, alguicida y clarificador","SANITIZER","GRAMS",4,.5,"Reposición semanal en boya","Cada 2 a 3 semanas",2000,true,false,"Colocar en boya flotante o skimmer con la bomba en marcha."],
  ["sal_piscina","Sal Pura para Clorador","Reposición para electrólisis salina","SANITIZER","GRAMS",50,.4,"Reposición mensual según nivel","Control cada 30 a 45 días",25000,false,true,"Esparcir por el perímetro con el clorador apagado y filtrar 6 horas antes de reactivar."],
  ["baja_ph","Reductor de pH Líquido (pH-)","Baja alcalinidad y evita sarro/irritación","PH_BALANCE","MILLILITERS",10,.6,"Según medición (ideal 7,2 – 7,6)","Control quincenal",3000,true,true,"Diluir en balde con agua y volcar frente a los retornos con bomba encendida."],
  ["sube_ph","Incrementador de pH (pH+)","Corrige agua ácida por lluvias intensas","PH_BALANCE","GRAMS",10,.7,"Cuando el pH baje de 7,2","Tras lluvias fuertes",2000,true,true,"Disolver en agua tibia y distribuir en forma pareja con el filtro funcionando."],
  ["alguicida","Alguicida Concentrado","Previene agua verde y paredes resbaladizas","ALGAE","MILLILITERS",3,.6,"1 vez por semana","Cada 15 a 20 días",1000,true,true,"Aplicar después de cepillar paredes y dejar filtrar al menos 4 horas."],
  ["clarificador","Clarificador / Floculante","Agrupa partículas para recuperar brillo","CLARIFIER","MILLILITERS",4,.5,"Cada 10 días o tras mucho uso","Solo si pierde transparencia",1500,true,true,"Dejar decantar toda la noche con la bomba apagada y luego pasar barrefondo al desagüe."],
  ["invernador","Invernador Multiacción","Mantiene el agua estable en temporada fría","SPECIALTY","MILLILITERS",5,1,"No requerido en verano","Cada 30 días en invierno",1000,true,true,"Ideal antes de cubrir la piscina; reduce drásticamente el consumo de cloro."],
  ["secuestrante_metales","Secuestrante de Metales y Cal","Evita manchas de hierro/cobre y turbidez","SPECIALTY","MILLILITERS",5,.8,"Al llenar o reponer agua de pozo","Según dureza del agua",500,true,true,"Aplicar antes de clorar si llenás la piscina con agua de pozo."],
  ["estabilizador","Estabilizador de Cloro","Protege el cloro libre de los rayos UV","SPECIALTY","GRAMS",15,.5,"Inicio de temporada o tras recambio","Solo si se renueva el agua",1000,true,true,"Colocar en el skimmer lentamente; tarda hasta 24 h en disolverse por completo."]
].map(([id,name,subtitle,category,unit,doseper1000l,winterdosemultiplier,summerfrequency,winterfrequency,stockamount,supportschlorine,supportssalt,usagetip]) => ({
  id,name,subtitle,category,unit,doseper1000l,winterdosemultiplier,summerfrequency,winterfrequency,stockamount,supportschlorine,supportssalt,usagetip
}));

const categoryLabels = { SANITIZER:"Desinfección", PH_BALANCE:"Control de pH", ALGAE:"Antialgas", CLARIFIER:"Clarificador", SPECIALTY:"Especiales" };
const expenseCategories = { CHEMICALS:"Químicos", ACCESSORIES:"Accesorios", MAINTENANCE:"Limpieza y service", WATER_ENERGY:"Agua y energía", OTHER:"Otros" };
const navItems = [
  ["home","⌂","Inicio"],["calculator","◎","Calculadora"],["products","▣","Productos"],["expenses","$","Gastos"]
];

const defaultConfig = {
  id:1,name:"Mi Piscina",shape:"RECTANGULAR",system:"CHLORINE",
  season:(new Date().getMonth() >= 11 || new Date().getMonth() <= 2) ? "SUMMER":"WINTER",
  lengthm:8,widthm:4,diameterm:4.5,depthminm:1.2,depthmaxm:1.8,manualliters:null
};

let state = {
  route:"home",
  config:loadLocal("poolConfig",defaultConfig),
  products:loadLocal("poolProducts",productsSeed),
  expenses:loadLocal("poolExpenses",[])
};

function loadLocal(key,fallback) {
  try { const value = localStorage.getItem(key); return value ? JSON.parse(value) : fallback; }
  catch { return fallback; }
}
function saveLocal() {
  localStorage.setItem("poolConfig",JSON.stringify(state.config));
  localStorage.setItem("poolProducts",JSON.stringify(state.products));
  localStorage.setItem("poolExpenses",JSON.stringify(state.expenses));
}
function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, char => ({ "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#039;" })[char]);
}
function headers(extra={}) {
  return { apikey:SUPABASE_KEY, Authorization:`Bearer ${SUPABASE_KEY}`, "Content-Type":"application/json", ...extra };
}
async function api(path, options={}) {
  const response = await fetch(`${REST}/${path}`, { ...options, headers:headers(options.headers) });
  if (!response.ok) throw new Error(`Supabase ${response.status}: ${await response.text()}`);
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}
function syncStatus(text) {
  document.getElementById("sync-status").textContent = text;
}
function toast(message) {
  const el=document.getElementById("toast");
  el.textContent=message;
  el.classList.add("show");
  clearTimeout(el._timer);
  el._timer=setTimeout(()=>el.classList.remove("show"),2600);
}
function currency(value) {
  return new Intl.NumberFormat("es-AR",{style:"currency",currency:"ARS",maximumFractionDigits:0}).format(value);
}
function liters() {
  if (state.config.manualliters && state.config.manualliters > 0) return Math.round(state.config.manualliters);
  const average=(Number(state.config.depthminm)+Number(state.config.depthmaxm))/2;
  let cubic;
  if(state.config.shape==="CIRCULAR") cubic=Math.PI*(Number(state.config.diameterm)/2)**2*average;
  else if(state.config.shape==="OVAL") cubic=Number(state.config.lengthm)*Number(state.config.widthm)*average*.89;
  else if(state.config.shape==="KIDNEY") cubic=Number(state.config.lengthm)*Number(state.config.widthm)*average*.85;
  else cubic=Number(state.config.lengthm)*Number(state.config.widthm)*average;
  return Math.max(0,Math.round(cubic*1000));
}
function formatLiters(value) { return new Intl.NumberFormat("es-AR").format(value)+" L"; }
function dose(product,multiplier=1) {
  const seasonMultiplier=state.config.season==="WINTER"?product.winterdosemultiplier:1;
  return liters()/1000*product.doseper1000l*seasonMultiplier*multiplier;
}
function stockText(product) {
  if(product.unit==="GRAMS") return product.stockamount>=1000 ? `${(product.stockamount/1000).toLocaleString("es-AR",{maximumFractionDigits:2})} kg` : `${product.stockamount.toLocaleString("es-AR",{maximumFractionDigits:1})} g`;
  return product.stockamount>=1000 ? `${(product.stockamount/1000).toLocaleString("es-AR",{maximumFractionDigits:2})} L` : `${product.stockamount.toLocaleString("es-AR",{maximumFractionDigits:1})} ml`;
}
function doseText(product,multiplier=1) {
  const amount=dose(product,multiplier);
  if(product.unit==="GRAMS") return amount>=1000 ? `${(amount/1000).toLocaleString("es-AR",{maximumFractionDigits:2})} kg` : `${amount.toLocaleString("es-AR",{maximumFractionDigits:1})} g`;
  return amount>=1000 ? `${(amount/1000).toLocaleString("es-AR",{maximumFractionDigits:2})} L` : `${amount.toLocaleString("es-AR",{maximumFractionDigits:1})} ml`;
}

async function initialize() {
  setupNavigation();
  await syncFromSupabase();
  render();
}
async function syncFromSupabase() {
  try {
    syncStatus("Sincronizando...");
    let [configRows,productRows,expenseRows] = await Promise.all([
      api("pool_config?select=*"),
      api("products?select=*"),
      api("expenses?select=*")
    ]);
    if(configRows.length===0) {
      await api("pool_config", {method:"POST", headers:{Prefer:"resolution=merge-duplicates,return=representation"}, body:JSON.stringify(defaultConfig)});
      configRows=[defaultConfig];
    }
    if(productRows.length===0) {
      await api("products", {method:"POST", headers:{Prefer:"return=representation"}, body:JSON.stringify(productsSeed)});
      productRows=productsSeed;
    }
    state.config=configRows.find(row=>row.id===1)||configRows[0]||state.config;
    state.products=productRows.length?productRows:state.products;
    state.expenses=expenseRows.length?expenseRows:state.expenses;
    saveLocal();
    syncStatus("Supabase conectado");
  } catch(error) {
    console.warn(error);
    syncStatus("Modo local");
  }
}

function setupNavigation() {
  document.getElementById("bottom-nav").innerHTML=navItems.map(([route,icon,label]) =>
    `<button class="nav-btn" data-route="${route}" title="${label}"><span>${icon}</span><span>${label}</span></button>`
  ).join("");
  document.querySelectorAll("[data-route]").forEach(button=>{
    button.addEventListener("click",()=>{ state.route=button.dataset.route; render(); });
  });
}

function render() {
  document.querySelectorAll("[data-route]").forEach(button=>button.classList.toggle("active",button.dataset.route===state.route));
  if(state.route==="home") renderHome();
  if(state.route==="calculator") renderCalculator();
  if(state.route==="products") renderProducts();
  if(state.route==="expenses") renderExpenses();
}
function pageHeader(title,subtitle) {
  return `<header class="page-header"><div><h1>${title}</h1><p>${subtitle}</p></div></header>`;
}
function relevantProducts() {
  return state.products.filter(product=>state.config.system==="SALT"?product.supportssalt:product.supportschlorine);
}
function renderHome() {
  const relevant=relevantProducts();
  const low=relevant.filter(product=>product.stockamount<dose(product));
  const total=state.expenses.filter(expense=>expense.season===state.config.season).reduce((sum,e)=>sum+Number(e.amount),0);
  const shapeLabel=state.config.shape==="RECTANGULAR"?"Rectangular":state.config.shape==="CIRCULAR"?"Circular":state.config.shape==="OVAL"?"Ovalada":"Irregular";
  const systemLabel=state.config.system==="SALT"?"Clorador salino":"Cloro tradicional";
  const cubic=(liters()/1000).toLocaleString("es-AR",{maximumFractionDigits:1});
  const routineAdvice=state.config.season==="SUMMER"
    ? "Temporada alta: filtrá 8 a 10 horas al día y aplicá cloro al atardecer para evitar evaporación por UV."
    : "Temporada fría: reducí el filtrado y protegé el agua con invernador.";
  document.getElementById("main-content").innerHTML=`<div class="pool-home">
    <section class="pool-hero">
      <div class="pool-hero-inner">
        <div class="pool-hero-top">
          <div class="pool-title"><span class="pool-title-mark">M</span><span>${escapeHtml(state.config.name)}</span></div>
          <button class="measure-btn" data-go="calculator">⌁&nbsp; Medidas</button>
        </div>
        <p class="volume-label">Volumen calculado</p>
        <div class="pool-volume">${liters().toLocaleString("es-AR")} L <small>(${cubic} m³)</small></div>
        <div class="pool-tags"><span>${shapeLabel}</span><span>${systemLabel}</span></div>
      </div>
    </section>
    <div class="pool-body">
      <p class="season-label">Temporada activa</p>
      <div class="season-grid">
        <button class="season-card ${state.config.season==="SUMMER"?"active":""}" data-season="SUMMER"><span class="season-icon">☀</span><span><strong>Verano</strong><small>Uso intensivo</small></span></button>
        <button class="season-card ${state.config.season==="WINTER"?"active":""}" data-season="WINTER"><span class="season-icon">❄</span><span><strong>Invierno</strong><small>Mantenimiento</small></span></button>
      </div>
      <div class="dashboard-grid">
        <article class="dashboard-card"><span class="muted">Gasto Verano</span><div class="dashboard-value">${currency(total)}</div><small>${state.expenses.filter(e=>e.season===state.config.season).length} compras registradas</small></article>
        <article class="dashboard-card"><span class="muted">Stock productos</span><div class="dashboard-value">${low.length?"Atención":"Stock completo"}</div><small>${relevant.length} productos activos</small></article>
      </div>
      <button class="water-check" data-go="products"><span class="water-check-icon">?</span><span><strong>¿Cómo está tu agua?</strong><small>Elegí síntomas y mirá qué producto usar con dosis exactas</small></span><span>→</span></button>
      <article class="routine-card">
        <div class="routine-head"><strong>Rutina de ${state.config.season==="SUMMER"?"Verano":"Invierno"}</strong><span class="routine-pill">${state.config.season==="SUMMER"?"Cloro intensivo":"Mantenimiento"}</span></div>
        <p class="routine-advice">${routineAdvice}</p>
        <div class="routine-step"><div class="routine-step-head"><span>${state.config.season==="SUMMER"?"Filtrado diario":"Filtrado de mantenimiento"}</span><span>${state.config.season==="SUMMER"?"Todos los días · 8 a 10 hs":"Todos los días · 2 a 3 hs"}</span></div><p>${state.config.season==="SUMMER"?"Dividí en dos ciclos diurnos y vaciá los canastos de skimmers.":"Alcanza para mover el agua y evitar estancamiento o heladas en cañerías."}</p></div>
      </article>
    </div>
  </div>`;
  bindGoButtons();
  document.querySelectorAll("[data-season]").forEach(button=>button.addEventListener("click",async()=>{
    state.config.season=button.dataset.season;
    saveLocal();
    try { await api("pool_config?id=eq.1",{method:"PATCH",body:JSON.stringify({season:state.config.season})}); } catch {}
    renderHome();
  }));
}

function renderCalculator() {
  const c=state.config;
  document.getElementById("main-content").innerHTML=`<div class="page">
    ${pageHeader("Calculadora","Configurá el volumen y el sistema de tratamiento")}
    <form class="card" id="calculator-form">
      <div class="grid grid-2">
        <div class="field"><label>Nombre</label><input name="name" value="${escapeHtml(c.name)}" required></div>
        <div class="field"><label>Forma</label><select name="shape">${["RECTANGULAR","CIRCULAR","OVAL","KIDNEY"].map(v=>`<option value="${v}" ${c.shape===v?"selected":""}>${{RECTANGULAR:"Rectangular",CIRCULAR:"Circular",OVAL:"Ovalada",KIDNEY:"Riñón / Irregular"}[v]}</option>`).join("")}</select></div>
        <div class="field"><label>Sistema</label><select name="system"><option value="CHLORINE" ${c.system==="CHLORINE"?"selected":""}>Cloro tradicional</option><option value="SALT" ${c.system==="SALT"?"selected":""}>Clorador salino</option></select></div>
        <div class="field"><label>Temporada</label><select name="season"><option value="SUMMER" ${c.season==="SUMMER"?"selected":""}>Verano</option><option value="WINTER" ${c.season==="WINTER"?"selected":""}>Invierno</option></select></div>
        <div class="field"><label>Largo (m)</label><input name="lengthm" type="number" min="0" step="0.1" value="${c.lengthm}"></div>
        <div class="field"><label>Ancho (m)</label><input name="widthm" type="number" min="0" step="0.1" value="${c.widthm}"></div>
        <div class="field"><label>Diámetro (m)</label><input name="diameterm" type="number" min="0" step="0.1" value="${c.diameterm}"></div>
        <div class="field"><label>Profundidad mínima (m)</label><input name="depthminm" type="number" min="0" step="0.1" value="${c.depthminm}"></div>
        <div class="field"><label>Profundidad máxima (m)</label><input name="depthmaxm" type="number" min="0" step="0.1" value="${c.depthmaxm}"></div>
        <div class="field"><label>Litros manuales (opcional)</label><input name="manualliters" type="number" min="0" value="${c.manualliters||""}" placeholder="Se usa si se completa"></div>
      </div>
      <div class="card" style="box-shadow:none;background:var(--primary-soft)">
        <strong>Volumen estimado:</strong> ${formatLiters(liters())}
      </div>
      <button class="btn btn-primary wide" style="margin-top:14px" type="submit">Guardar configuración</button>
    </form>
  </div>`;
  document.getElementById("calculator-form").addEventListener("submit",saveConfig);
  document.querySelectorAll("#calculator-form input,#calculator-form select").forEach(el=>el.addEventListener("change",()=>{
    const form=new FormData(document.getElementById("calculator-form"));
    previewConfig(form);
  }));
}
function previewConfig(form) {
  const old=state.config;
  state.config={...old,
    name:String(form.get("name")||old.name),shape:String(form.get("shape")),system:String(form.get("system")),season:String(form.get("season")),
    lengthm:Number(form.get("lengthm")),widthm:Number(form.get("widthm")),diameterm:Number(form.get("diameterm")),
    depthminm:Number(form.get("depthminm")),depthmaxm:Number(form.get("depthmaxm")),
    manualliters:form.get("manualliters")?Number(form.get("manualliters")):null
  };
  const card=document.querySelector("#calculator-form .card");
  if(card) card.innerHTML=`<strong>Volumen estimado:</strong> ${formatLiters(liters())}`;
}
async function saveConfig(event) {
  event.preventDefault();
  previewConfig(new FormData(event.currentTarget));
  saveLocal();
  try {
    await api("pool_config?id=eq.1",{method:"PATCH",headers:{Prefer:"return=representation"},body:JSON.stringify(state.config)});
    syncStatus("Supabase conectado");
  } catch(error){ syncStatus("Guardado local"); }
  toast("Configuración guardada");
  render();
}

let productFilter=null;
function renderProducts() {
  const products=relevantProducts().filter(p=>!productFilter||p.category===productFilter);
  const categories=[...new Set(relevantProducts().map(p=>p.category))];
  document.getElementById("main-content").innerHTML=`<div class="page">
    ${pageHeader("Productos y stock",`Dosis exactas para ${formatLiters(liters())} · Temporada ${state.config.season==="SUMMER"?"Verano":"Invierno"}`)}
    <div class="filters">
      <button class="filter ${!productFilter?"active":""}" data-filter="">Todos (${relevantProducts().length})</button>
      ${categories.map(category=>`<button class="filter ${productFilter===category?"active":""}" data-filter="${category}">${categoryLabels[category]} (${relevantProducts().filter(p=>p.category===category).length})</button>`).join("")}
    </div>
    <div class="grid">
      ${products.map(productCard).join("")}
    </div>
  </div>`;
  document.querySelectorAll("[data-filter]").forEach(button=>button.addEventListener("click",()=>{productFilter=button.dataset.filter||null;renderProducts();}));
  document.querySelectorAll("[data-action]").forEach(button=>button.addEventListener("click",()=>handleProductAction(button.dataset.action,button.dataset.id)));
  document.querySelectorAll("[data-tip]").forEach(button=>button.addEventListener("click",()=>toggleTip(button.dataset.tip)));
}
function productCard(product) {
  const required=dose(product);
  const enough=product.stockamount>=required;
  const doses=required?Math.floor(product.stockamount/required):0;
  const progress=Math.min(100,required?product.stockamount/(required*6)*100:0);
  return `<article class="card product-card" id="product-${product.id}">
    <div class="product-head"><div><h3>${escapeHtml(product.name)}</h3><span class="muted">${escapeHtml(product.subtitle)}</span></div><span class="pill">${categoryLabels[product.category]||product.category}</span></div>
    <div class="dose-box"><span class="muted">Dosis recomendada (${state.config.season==="SUMMER"?"Verano":"Invierno"})</span><div class="metric" style="font-size:26px">${doseText(product)}</div><div class="muted">${state.config.season==="SUMMER"?escapeHtml(product.summerfrequency):escapeHtml(product.winterfrequency)}</div></div>
    <div><div class="stock-row"><strong>Stock: ${stockText(product)}</strong><span class="muted">${doses?"Alcanza para "+doses+" dosis":"Sin dosis completa"}</span></div><div class="progress" style="margin-top:8px"><span style="width:${progress}%"></span></div></div>
    ${enough?"":`<div class="warning">Stock insuficiente para la dosis actual</div>`}
    <div class="btn-row"><button class="btn btn-primary" data-action="apply" data-id="${product.id}" ${product.stockamount<=0?"disabled":""}>Aplicar dosis</button><button class="btn btn-secondary" data-action="restock" data-id="${product.id}">Reponer stock</button></div>
    <button class="btn btn-secondary wide" data-tip="${product.id}">Ver modo de uso</button>
  </article>`;
}
async function handleProductAction(action,id) {
  const product=state.products.find(p=>p.id===id);
  if(action==="apply") {
    const amount=dose(product);
    product.stockamount=Math.max(0,product.stockamount-amount);
    saveLocal();
    try { await api(`products?id=eq.${encodeURIComponent(id)}`,{method:"PATCH",body:JSON.stringify({stockamount:product.stockamount})}); } catch {}
    toast(`Aplicado: ${doseText(product)} de ${product.name}`);
  }
  if(action==="restock") openRestockDialog(product);
  renderProducts();
  syncStatus(document.getElementById("sync-status").textContent.includes("conectando")?"Supabase conectado":document.getElementById("sync-status").textContent);
}
function toggleTip(id) {
  const card=document.getElementById(`product-${id}`);
  const product=state.products.find(p=>p.id===id);
  const existing=card.querySelector(".usage-tip");
  if(existing) existing.remove();
  else {
    const tip=document.createElement("div");
    tip.className="usage-tip muted";
    tip.textContent=product.usagetip;
    card.appendChild(tip);
  }
}

let expenseFilter=null;
function renderExpenses() {
  const filtered=state.expenses.filter(expense=>!expenseFilter||expense.season===expenseFilter);
  const total=filtered.reduce((sum,e)=>sum+Number(e.amount),0);
  const byCategory=Object.keys(expenseCategories).map(category=>[category,filtered.filter(e=>e.category===category).reduce((sum,e)=>sum+Number(e.amount),0)]).filter(([,amount])=>amount>0);
  const byMonth={};
  filtered.forEach(expense=>{const date=new Date(expense.timestampmillis||Date.now());const key=date.toLocaleDateString("es-AR",{month:"long",year:"numeric"});byMonth[key]=(byMonth[key]||0)+Number(expense.amount);});
  document.getElementById("main-content").innerHTML=`<div class="page">
    ${pageHeader("Gastos de temporada","Totales por categoría y movimiento")}
    <div class="filters">
      <button class="filter ${!expenseFilter?"active":""}" data-expense-filter="">Todas</button>
      <button class="filter ${expenseFilter==="SUMMER"?"active":""}" data-expense-filter="SUMMER">Verano</button>
      <button class="filter ${expenseFilter==="WINTER"?"active":""}" data-expense-filter="WINTER">Invierno</button>
    </div>
    <article class="card hero-card"><span class="muted">Total</span><div class="metric">${currency(total)}</div><button class="btn" style="background:white;color:var(--primary)" data-add-expense>+ Registrar gasto</button></article>
    ${byCategory.length?`<div class="grid grid-2" style="margin-top:16px"><article class="card"><h3>Por categoría</h3>${byCategory.map(([category,amount])=>`<div class="month-row"><span>${expenseCategories[category]}</span><strong>${currency(amount)}</strong></div>`).join("")}</article><article class="card"><h3>Mes por mes</h3><div class="month-list">${Object.entries(byMonth).map(([month,amount])=>`<div class="month-row"><span>${escapeHtml(month)}</span><strong>${currency(amount)}</strong></div>`).join("")}</div></article></div>`:""}
    <div class="grid" style="margin-top:16px">${filtered.length?filtered.map(expenseRow).join(""):`<article class="card"><h3>Todavía no hay gastos</h3><p class="muted">Registrá una compra o una reposición de stock.</p></article>`}</div>
  </div>`;
  document.querySelectorAll("[data-expense-filter]").forEach(button=>button.addEventListener("click",()=>{expenseFilter=button.dataset.expenseFilter||null;renderExpenses();}));
  document.querySelector("[data-add-expense]").addEventListener("click",openExpenseDialog);
  document.querySelectorAll("[data-delete-expense]").forEach(button=>button.addEventListener("click",()=>deleteExpense(button.dataset.deleteExpense)));
}
function expenseRow(expense) {
  const date=new Date(expense.timestampmillis||Date.now()).toLocaleDateString("es-AR");
  return `<article class="card expense-row"><div class="expense-main"><strong>${escapeHtml(expense.description)}</strong><span class="muted">${expenseCategories[expense.category]} · ${expense.season==="SUMMER"?"Verano":"Invierno"} · ${date}</span></div><div class="expense-actions"><strong>${currency(expense.amount)}</strong><button class="btn btn-danger" data-delete-expense="${expense.id}">Eliminar</button></div></article>`;
}
async function deleteExpense(id) {
  state.expenses=state.expenses.filter(expense=>String(expense.id)!==String(id));
  saveLocal();
  try { await api(`expenses?id=eq.${encodeURIComponent(id)}`,{method:"DELETE"}); } catch {}
  toast("Gasto eliminado");
  renderExpenses();
}

function openRestockDialog(product) {
  openDialog("Reponer stock",`
    <div class="field"><label>Cantidad a agregar</label><input name="amount" type="number" min="0.01" step="0.01" required></div>
    <div class="field"><label>Unidad</label><select name="unit"><option value="${product.unit==="GRAMS"?1:1}">${product.unit==="GRAMS"?"gramos / kilos":"ml / litros"}</option></select></div>
    <div class="field"><label>Costo de compra (opcional)</label><input name="cost" type="number" min="0" step="1"></div>
  `,async data=>{
    const raw=Number(data.amount);
    const amount=raw>0?raw:0;
    if(!amount) return;
    product.stockamount+=amount;
    const cost=Number(data.cost||0);
    if(cost>0) {
      state.expenses.unshift({id:Date.now(),description:`Reposición ${product.name}`,amount:cost,category:"CHEMICALS",season:state.config.season,timestampmillis:Date.now()});
    }
    saveLocal();
    try {
      await api(`products?id=eq.${encodeURIComponent(product.id)}`,{method:"PATCH",body:JSON.stringify({stockamount:product.stockamount})});
      if(cost>0) await api("expenses",{method:"POST",body:JSON.stringify({description:`Reposición ${product.name}`,amount:cost,category:"CHEMICALS",season:state.config.season,timestampmillis:Date.now()})});
    } catch {}
    toast("Stock actualizado");
  });
}
function openExpenseDialog() {
  openDialog("Registrar gasto",`
    <div class="field"><label>Descripción</label><input name="description" required></div>
    <div class="field"><label>Importe</label><input name="amount" type="number" min="0.01" step="0.01" required></div>
    <div class="field"><label>Categoría</label><select name="category">${Object.entries(expenseCategories).map(([v,l])=>`<option value="${v}">${l}</option>`).join("")}</select></div>
    <div class="field"><label>Temporada</label><select name="season"><option value="SUMMER">Verano</option><option value="WINTER" ${state.config.season==="WINTER"?"selected":""}>Invierno</option></select></div>
  `,async data=>{
    if(!data.description||Number(data.amount)<=0)return;
    const expense={id:Date.now(),description:data.description.trim(),amount:Number(data.amount),category:data.category,season:data.season,timestampmillis:Date.now()};
    state.expenses.unshift(expense);
    saveLocal();
    try { await api("expenses",{method:"POST",headers:{Prefer:"return=representation"},body:JSON.stringify({description:expense.description,amount:expense.amount,category:expense.category,season:expense.season,timestampmillis:expense.timestampmillis})}); } catch {}
    toast("Gasto registrado");
  });
}
function openDialog(title,html,onSubmit) {
  const dialog=document.getElementById("form-dialog");
  document.getElementById("dialog-content").innerHTML=`<h2>${escapeHtml(title)}</h2>${html}`;
  dialog._onSubmit=onSubmit;
  dialog.showModal();
}
document.getElementById("dialog-cancel").addEventListener("click",()=>document.getElementById("form-dialog").close());
document.getElementById("dialog-form").addEventListener("submit",async event=>{
  event.preventDefault();
  const data=Object.fromEntries(new FormData(event.currentTarget));
  await document.getElementById("form-dialog")._onSubmit(data);
  document.getElementById("form-dialog").close();
  render();
});
function bindGoButtons() {
  document.querySelectorAll("[data-go]").forEach(button=>button.addEventListener("click",()=>{state.route=button.dataset.go;render();}));
}

initialize();
