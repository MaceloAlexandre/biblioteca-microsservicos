const API_LIVROS = "/api/livros";
const API_EMPRESTIMOS = "/api/emprestimos";

const ESTILOS = {
  "capa-dura": { cores: ["#6e1f1f", "#1f3350", "#2d4a32", "#4a2b45", "#1f4f4f", "#5a3a1e", "#2b2b2b"], tinta: "#e6c56f" },
  brochura: { cores: ["#c4532b", "#2f6f8f", "#c9932f", "#3d7a4f", "#8a2f3c", "#222222", "#5b4b8a"], tinta: "#fbf6ea" },
  couro: { cores: ["#4a2416", "#33201a", "#5a1e1e", "#3a2c1c"], tinta: "#e6c56f" },
  clara: { cores: ["#ece3cf", "#e4dccb", "#efe9dc", "#dbe3dd"], tinta: "#2a2622" },
};
const NOMES_ESTILOS = Object.keys(ESTILOS);

let livros = [];
let emprestimos = [];

const $ = (sel) => document.querySelector(sel);

async function api(url, opcoes = {}) {
  const resposta = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...opcoes,
  });
  if (!resposta.ok) {
    const corpo = await resposta.json().catch(() => ({}));
    throw new Error(corpo.mensagem || `Algo deu errado (HTTP ${resposta.status}).`);
  }
  return resposta.status === 204 ? null : resposta.json();
}

async function carregar() {
  try {
    livros = await api(API_LIVROS);
  } catch {
    livros = null;
  }
  try {
    emprestimos = await api(API_EMPRESTIMOS);
  } catch {
    emprestimos = null;
  }
  desenharEstante();
  desenharFichas();
}

function hash(texto) {
  let h = 0;
  for (const c of texto) h = (h * 31 + c.charCodeAt(0)) | 0;
  return Math.abs(h);
}

function sobrenome(autor) {
  const primeiro = autor.replace(/ et al\.?$/, "").split(/ e |,/)[0].trim();
  const partes = primeiro.split(" ").filter((p) => !/^(Jr\.?|Filho|Neto)$/.test(p));
  return partes[partes.length - 1];
}

function abreviar(texto, limite) {
  return texto.length > limite ? texto.slice(0, limite - 1).trimEnd() + "…" : texto;
}

function medidas(livro) {
  const hAutor = hash(livro.autor);
  const hLivro = hash(livro.id);
  const estilo = NOMES_ESTILOS[hAutor % NOMES_ESTILOS.length];
  const { cores, tinta } = ESTILOS[estilo];
  return {
    estilo,
    tinta,
    cor: cores[(hAutor >> 3) % cores.length],
    largura: 34 + (hLivro % 28),
    altura: 168 + (hAutor % 30) + (hLivro % 7),
  };
}

function criarLivro(livro, m) {
  const botao = document.createElement("button");
  botao.className = `livro ${m.estilo}` + (livro.disponivel ? "" : " emprestado");
  botao.style.setProperty("--cor", m.cor);
  botao.style.setProperty("--tinta", m.tinta);
  botao.style.width = `${m.largura}px`;
  botao.style.height = `${m.altura}px`;
  botao.title = `${livro.titulo} — ${livro.autor}`;
  botao.innerHTML = `
    <span class="titulo"></span>
    <span class="autor"></span>
    <span class="selo"></span>
    ${livro.disponivel ? "" : '<i class="fita"></i>'}`;
  const espaco = m.estilo === "couro" ? m.altura * 0.6 - 14 : m.altura - 72;
  const limite = Math.floor(espaco / 5.6);
  botao.querySelector(".titulo").textContent = abreviar(livro.titulo, limite);
  botao.querySelector(".autor").textContent = sobrenome(livro.autor);
  botao.addEventListener("click", () => abrirFichaLivro(livro));
  return botao;
}

const PLANTA = `<svg class="enfeite" width="46" height="70" viewBox="0 0 46 70" aria-hidden="true">
  <path d="M23 40 C 10 30 6 14 12 4 C 20 14 24 26 23 40 Z" fill="#6fa35f"/>
  <path d="M23 40 C 34 30 40 18 36 8 C 28 16 23 28 23 40 Z" fill="#87b873"/>
  <path d="M23 42 C 16 36 4 36 2 28 C 12 26 20 32 23 42 Z" fill="#5a8f4e"/>
  <path d="M8 42 H38 L34 70 H12 Z" fill="#c4704f"/><rect x="6" y="40" width="34" height="7" rx="2" fill="#d98563"/>
</svg>`;

const LANTERNA = `<svg class="enfeite" width="34" height="62" viewBox="0 0 34 62" aria-hidden="true">
  <path d="M17 2 v8" stroke="#3a2a1c" stroke-width="2"/><rect x="7" y="10" width="20" height="5" rx="2" fill="#3a2a1c"/>
  <rect x="9" y="15" width="16" height="36" rx="3" fill="#ffd98a" opacity=".9"/>
  <ellipse cx="17" cy="34" rx="5" ry="9" fill="#ffb347"/>
  <rect x="5" y="51" width="24" height="7" rx="2" fill="#3a2a1c"/>
</svg>`;

const PILHA = `<svg class="enfeite" width="70" height="44" viewBox="0 0 70 44" aria-hidden="true">
  <rect x="4" y="30" width="62" height="12" rx="2" fill="#1f3350"/><rect x="4" y="34" width="62" height="2" fill="#e6c56f" opacity=".7"/>
  <rect x="9" y="18" width="52" height="12" rx="2" fill="#6e1f1f"/><rect x="9" y="22" width="52" height="2" fill="#e6c56f" opacity=".7"/>
  <rect x="6" y="6" width="56" height="12" rx="2" fill="#ece3cf"/><rect x="6" y="10" width="56" height="2" fill="#2d4a32" opacity=".7"/>
</svg>`;

const ENFEITES = [PLANTA, LANTERNA, PILHA];
const ESPACO_ENFEITE = 84;

function desenharEstante() {
  const estante = $("#estante");
  estante.innerHTML = "";

  if (livros === null) {
    estante.innerHTML = `<div class="prateleira"><p class="estante-vazia">A estante não respondeu…<br>o ms-livro está ligado?</p></div>`;
    return;
  }
  if (livros.length === 0) {
    estante.innerHTML = `<div class="prateleira"><p class="estante-vazia">Nenhum livro por aqui ainda.<br>Que tal guardar o primeiro?</p></div>`;
    return;
  }

  const ordenados = [...livros].sort(
    (a, b) => sobrenome(a.autor).localeCompare(sobrenome(b.autor), "pt-BR") || a.anoPublicacao - b.anoPublicacao
  );
  const larguraUtil = estante.clientWidth - 60 - ESPACO_ENFEITE;

  const prateleiras = [[]];
  let ocupado = 0;
  for (const livro of ordenados) {
    const m = medidas(livro);
    if (ocupado + m.largura > larguraUtil && prateleiras.at(-1).length > 0) {
      prateleiras.push([]);
      ocupado = 0;
    }
    prateleiras.at(-1).push(criarLivro(livro, m));
    ocupado += m.largura + 1;
  }
  while (prateleiras.length < 3) prateleiras.push([]);

  prateleiras.forEach((itens, n) => {
    const prateleira = document.createElement("div");
    prateleira.className = "prateleira";
    prateleira.append(...itens);
    prateleira.insertAdjacentHTML(n % 2 ? "afterbegin" : "beforeend", ENFEITES[n % ENFEITES.length]);
    estante.appendChild(prateleira);
  });
}
function formatarData(iso) {
  const [ano, mes, dia] = iso.split("-");
  return `${dia}/${mes}/${ano}`;
}

function hojeISO(somarDias = 0) {
  const d = new Date();
  d.setDate(d.getDate() + somarDias);
  return d.toLocaleDateString("sv-SE");
}

function tituloDoLivro(id) {
  return livros?.find((l) => l.id === id)?.titulo ?? "Livro desconhecido";
}

function desenharFichas() {
  const lista = $("#listaEmprestimos");
  lista.innerHTML = "";

  if (emprestimos === null) {
    lista.innerHTML = `<p class="vazio">Não consegui ler as fichas. O ms-emprestimo está ligado?</p>`;
    return;
  }
  if (emprestimos.length === 0) {
    lista.innerHTML = `<p class="vazio">Nenhum livro emprestado agora. A biblioteca está em paz.</p>`;
    return;
  }

  const hoje = hojeISO();
  [...emprestimos]
    .sort((a, b) => a.dataDevolucao.localeCompare(b.dataDevolucao))
    .forEach((e) => {
      const atrasado = e.dataDevolucao < hoje;
      const ficha = document.createElement("article");
      ficha.className = "ficha" + (atrasado ? " atrasada" : "");
      ficha.innerHTML = `
        <h3></h3>
        <p>Leitor: <strong></strong></p>
        <p class="datas">Emprestado em ${formatarData(e.dataEmprestimo)} · devolver até ${formatarData(e.dataDevolucao)}</p>
        ${atrasado ? '<p class="atraso">Devolução atrasada</p>' : ""}
        <div class="botoes">
          <button class="btn btn-claro btn-mini" data-acao="editar">Editar</button>
          <button class="btn btn-verde btn-mini" data-acao="devolver">Devolver</button>
        </div>`;
      ficha.querySelector("h3").textContent = tituloDoLivro(e.livroId);
      ficha.querySelector("strong").textContent = e.nomeLeitor;
      ficha.querySelector('[data-acao="editar"]').addEventListener("click", () => abrirFormEmprestimo(e));
      ficha.querySelector('[data-acao="devolver"]').addEventListener("click", () => devolver(e));
      lista.appendChild(ficha);
    });
}
function abrirFichaLivro(livro) {
  const ficha = $("#fichaLivro");
  ficha.className = "ficha-livro";
  ficha.innerHTML = `
    <h3></h3>
    <span class="carimbo ${livro.disponivel ? "ok" : "nao"}">${livro.disponivel ? "DISPONÍVEL" : "EMPRESTADO"}</span>
    <dl>
      <dt>Autor</dt><dd data-campo="autor"></dd>
      <dt>Ano</dt><dd>${livro.anoPublicacao}</dd>
    </dl>
    <div class="botoes">
      <button class="btn btn-perigo" data-acao="remover">Remover</button>
      <button class="btn btn-claro" data-acao="editar">Editar</button>
      <button class="btn btn-verde" data-acao="emprestar" ${livro.disponivel ? "" : "disabled"}>Emprestar</button>
    </div>`;
  ficha.querySelector("h3").textContent = livro.titulo;
  ficha.querySelector('[data-campo="autor"]').textContent = livro.autor;
  ficha.querySelector('[data-acao="remover"]').addEventListener("click", () => removerLivro(livro));
  ficha.querySelector('[data-acao="editar"]').addEventListener("click", () => {
    $("#dlgLivro").close();
    abrirFormLivro(livro);
  });
  ficha.querySelector('[data-acao="emprestar"]').addEventListener("click", () => {
    $("#dlgLivro").close();
    abrirFormEmprestimo(null, livro.id);
  });
  $("#dlgLivro").showModal();
}
let livroEmEdicao = null;

function abrirFormLivro(livro = null) {
  livroEmEdicao = livro;
  const form = $("#formLivro");
  form.reset();
  $("#tituloFormLivro").textContent = livro ? "Editar livro" : "Novo livro";
  if (livro) {
    form.titulo.value = livro.titulo;
    form.autor.value = livro.autor;
    form.anoPublicacao.value = livro.anoPublicacao;
  }
  $("#dlgFormLivro").showModal();
}

$("#formLivro").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const form = evento.target;
  const dados = {
    titulo: form.titulo.value.trim(),
    autor: form.autor.value.trim(),
    anoPublicacao: Number(form.anoPublicacao.value),
  };
  try {
    if (livroEmEdicao) {
      await api(`${API_LIVROS}/${livroEmEdicao.id}`, { method: "PUT", body: JSON.stringify(dados) });
      avisar("Livro atualizado.");
    } else {
      await api(API_LIVROS, { method: "POST", body: JSON.stringify(dados) });
      avisar("Livro guardado na estante.");
    }
    $("#dlgFormLivro").close();
    carregar();
  } catch (e) {
    avisar(e.message, true);
  }
});

async function removerLivro(livro) {
  try {
    await api(`${API_LIVROS}/${livro.id}`, { method: "DELETE" });
    $("#dlgLivro").close();
    avisar(`"${livro.titulo}" saiu da estante.`);
    carregar();
  } catch (e) {
    avisar(e.message, true);
  }
}
let emprestimoEmEdicao = null;

function abrirFormEmprestimo(emprestimo = null, livroId = null) {
  emprestimoEmEdicao = emprestimo;
  const form = $("#formEmprestimo");
  form.reset();
  $("#tituloFormEmprestimo").textContent = emprestimo ? "Editar empréstimo" : "Emprestar livro";
  const opcoes = (livros ?? []).filter((l) => l.disponivel || l.id === emprestimo?.livroId);
  form.livroId.innerHTML = '<option value="">Escolha um livro…</option>';
  opcoes.forEach((l) => form.livroId.add(new Option(`${l.titulo} — ${l.autor}`, l.id)));

  form.livroId.value = emprestimo?.livroId ?? livroId ?? "";
  form.nomeLeitor.value = emprestimo?.nomeLeitor ?? "";
  form.dataDevolucao.value = emprestimo?.dataDevolucao ?? hojeISO(14);
  form.dataDevolucao.min = hojeISO();
  $("#dlgFormEmprestimo").showModal();
}

$("#formEmprestimo").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const form = evento.target;
  const dados = {
    livroId: form.livroId.value,
    nomeLeitor: form.nomeLeitor.value.trim(),
    dataDevolucao: form.dataDevolucao.value,
  };
  try {
    if (emprestimoEmEdicao) {
      await api(`${API_EMPRESTIMOS}/${emprestimoEmEdicao.id}`, { method: "PUT", body: JSON.stringify(dados) });
      avisar("Ficha de empréstimo atualizada.");
    } else {
      await api(API_EMPRESTIMOS, { method: "POST", body: JSON.stringify(dados) });
      avisar("Empréstimo carimbado. Boa leitura!");
    }
    $("#dlgFormEmprestimo").close();
    carregar();
  } catch (e) {
    avisar(e.message, true);
  }
});

async function devolver(emprestimo) {
  try {
    await api(`${API_EMPRESTIMOS}/${emprestimo.id}`, { method: "DELETE" });
    avisar(`"${tituloDoLivro(emprestimo.livroId)}" voltou para a estante.`);
    carregar();
  } catch (e) {
    avisar(e.message, true);
  }
}
let timerAviso;
function avisar(mensagem, erro = false) {
  const aviso = $("#aviso");
  aviso.textContent = mensagem;
  aviso.className = "aviso visivel" + (erro ? " erro" : "");
  clearTimeout(timerAviso);
  timerAviso = setTimeout(() => aviso.classList.remove("visivel"), 3500);
}
document.querySelectorAll("[data-fechar]").forEach((b) =>
  b.addEventListener("click", () => b.closest("dialog").close())
);
$("#btnNovoLivro").addEventListener("click", () => abrirFormLivro());
$("#btnNovoEmprestimo").addEventListener("click", () => abrirFormEmprestimo());

let timerResize;
window.addEventListener("resize", () => {
  clearTimeout(timerResize);
  timerResize = setTimeout(desenharEstante, 150);
});

carregar();
