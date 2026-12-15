// Aparência de cada time: o back só envia o código da cor (ORANGE, GREEN...)
const TIMES = {
  RED: "Red Rabbits", ORANGE: "Orange Ocelots", YELLOW: "Yellow Yaks", LIME: "Lime Llamas",
  GREEN: "Green Geckos", CYAN: "Cyan Coyotes", AQUA: "Aqua Axolotls", BLUE: "Blue Bats",
  PURPLE: "Purple Pandas", PINK: "Pink Parrots",
};
// Cor de cada time: borda das bolinhas e topo do card do jogador
const CORES = {
  RED: "#e0393e", ORANGE: "#e8781e", YELLOW: "#e6b800", LIME: "#6cc31f", GREEN: "#1f9e3a",
  CYAN: "#139e93", AQUA: "#1e9be0", BLUE: "#2f5fe0", PURPLE: "#8b35d6", PINK: "#e0559c",
};
// Ícone de cada jogo em img/jogo-*.png. Sem arquivo, o botão mostra a sigla
const ICONES = {
  MG_MELTDOWN: ["md", "MD"], MG_HOLE_IN_THE_WALL: ["hitw", "HW"], MG_TGTTOSAWAF: ["tgttos", "TG"],
  MG_SKY_BATTLE: ["sba", "SB"], MG_ACE_RACE: ["ar", "AR"], MG_RAILROAD_RUSH: ["rrr", "RR"],
};
const iconeTime = codigo => `img/time-${TIMES[codigo].toLowerCase().replace(" ", "-")}.png`;
const $ = id => document.getElementById(id);

// Foto em img/jogadores/<apelido>.png. Sem o arquivo, mostra o ícone do time
function fotoJogador({ apelido, time }) {
  const img = document.createElement("img");
  img.className = "time-icone foto"; // "foto" deixa a imagem redonda
  img.alt = apelido;
  img.onerror = () => { img.onerror = null; img.classList.remove("foto"); img.src = iconeTime(time); };
  img.src = `img/jogadores/${encodeURIComponent(apelido)}.png`;
  return img;
}

const ranking = $("ranking");
let campeonato;
let selecionado = null; // apelido do jogador marcado

// Ranking à esquerda. "linhas" vem na ordem certa: [{ time, moedas }]
function mostrarRanking(linhas) {
  ranking.replaceChildren();
  linhas.forEach(({ time, moedas }, i) => {
    const linha = document.createElement("div");
    linha.className = "time";
    linha.innerHTML = `
      <span class="pos">${i + 1}.</span>
      <img class="time-icone" src="${iconeTime(time)}" alt="">
      <div class="time-info"><b>${TIMES[time]}</b><small>${moedas} <span class="moeda"></span></small></div>
      <div class="bolas"></div>`;
    const bolas = linha.querySelector(".bolas");
    campeonato.jogadores.filter(j => j.time === time).forEach(jogador => {
      const bola = document.createElement("i");
      bola.style.setProperty("--cor-time", CORES[time]);
      bola.title = jogador.apelido;
      bola.classList.toggle("on", jogador.apelido === selecionado);
      bola.onclick = () => selecionar(jogador);
      const foto = fotoJogador(jogador);
      foto.className = "foto";
      foto.onerror = () => foto.remove(); // sem foto, fica a bolinha cinza
      bola.appendChild(foto);
      bolas.appendChild(bola);
    });
    ranking.appendChild(linha);
  });
}

// Seletor de jogadores: clicar numa bolinha mostra o jogador no card
function selecionar(jogador) {
  selecionado = jogador.apelido;
  marcarSelecionado();
  $("dNome").textContent = jogador.apelido;
  // Dados do perfil: a linha só aparece se estiver preenchida em dados/perfis.json
  [["dPronomes", jogador.pronomes], ["dNacionalidade", jogador.nacionalidade], ["dDescricao", jogador.descricao]]
    .forEach(([id, valor]) => {
      $(id).textContent = valor || "";
      $(id).hidden = !valor;
    });
  ligarRedes(jogador.redesSociais || []);
  $("dPos").textContent = campeonato.jogadores.indexOf(jogador) + 1;
  $("dMoedas").textContent = jogador.moedas;
  $("dTime").textContent = TIMES[jogador.time];
  $("dAvatar").replaceChildren(fotoJogador(jogador));
  $("dTopo").style.background = CORES[jogador.time];
}

// Cada ícone abre o link do jogador naquela rede; sem link, o ícone some
function ligarRedes(links) {
  document.querySelectorAll(".redes a").forEach(icone => {
    const sites = icone.dataset.sites.split(" ");
    const link = links.find(l => sites.some(site =>
      l.startsWith(`https://${site}/`) || l.startsWith(`https://www.${site}/`)));
    if (link) icone.href = link;
    else icone.removeAttribute("href");
    icone.hidden = !link;
  });
}

// Destaca o jogador escolhido nas bolinhas e na lista individual
function marcarSelecionado() {
  ranking.querySelectorAll(".bolas i").forEach(x => x.classList.toggle("on", x.title === selecionado));
  $("listaJogadores").querySelectorAll("li").forEach(x => x.classList.toggle("on", x.dataset.apelido === selecionado));
}

// Quadrado cinza da direita: todos os jogadores, já ordenados por moedas pelo back
function mostrarJogadores() {
  campeonato.jogadores.forEach((jogador, i) => {
    const item = document.createElement("li");
    item.dataset.apelido = jogador.apelido;
    item.innerHTML = `
      <span class="pos">${i + 1}.</span>
      <b></b>
      <span class="individual-moedas">${jogador.moedas} <span class="moeda"></span></span>`;
    item.querySelector("b").textContent = jogador.apelido;
    item.querySelector("b").before(fotoJogador(jogador));
    item.onclick = () => selecionar(jogador);
    $("listaJogadores").appendChild(item);
  });
}

// Palpite do time vencedor. Fica salvo só no navegador de quem escolheu
let palpite = null;
try { palpite = localStorage.getItem("palpite"); } catch { /* armazenamento bloqueado */ }

function mostrarPalpite() {
  $("palpiteTimes").querySelectorAll("button").forEach(b =>
    b.setAttribute("aria-pressed", b.dataset.time === palpite));
  $("palpiteEscolha").textContent = TIMES[palpite] ? `Your pick: ${TIMES[palpite]}` : "No team selected";
}

// Um botão por time, em ordem alfabética para não entregar o resultado
function montarPalpite() {
  campeonato.times.map(t => t.nome).sort((a, b) => TIMES[a].localeCompare(TIMES[b])).forEach(time => {
    const botao = document.createElement("button");
    botao.dataset.time = time;
    botao.style.setProperty("--cor-time", CORES[time]);
    botao.innerHTML = `<img src="${iconeTime(time)}" alt=""> ${TIMES[time]}`;
    botao.onclick = () => {
      palpite = palpite === time ? null : time; // clicar de novo desmarca
      try { localStorage.setItem("palpite", palpite ?? ""); } catch { /* segue sem salvar */ }
      mostrarPalpite();
    };
    $("palpiteTimes").appendChild(botao);
  });
  mostrarPalpite();
}

// Placar do Dodgebolt: ícone do time, rodadas vencidas e coroa do campeão
function mostrarPlacar({ campeao, vitorias, vice, vitoriasVice }) {
  [[campeao.nome, vitorias], [vice.nome, vitoriasVice]].forEach(([time, v]) => {
    const marcas = [1, 2].map(n => v >= n ? "ponto" : "ponto-vazio");
    marcas.push(v >= 3 ? "coroa" : "coroa-vazia");
    const imagens = marcas.map(m => `<img class="marca" src="img/${m}.png" alt="">`).join("");
    $("jogoTimes").insertAdjacentHTML("beforeend",
      `<span><img src="${iconeTime(time)}" alt="${TIMES[time]}">${imagens}</span>`);
  });
}

// A API só envia os jogos das rodadas, então o texto da final fica aqui (igual ao de dados/jogos.json)
const DESCRICAO_FINAL = "It’s an elimination game where the aim is to remain as the last team standing. Dodgebolt is played as a best of five, and the first team to reach three wins will become the MCC event winners!";

// Sem rodada = final (Dodgebolt), com o ranking total do evento
function mostrarJogo(rodada) {
  const total = campeonato.rodadas.length + 1;
  const final = !rodada;
  $("jogoRotulo").textContent = final ? "Final Game" : "Game";
  $("jogoNome").textContent = final ? `( ${total} / ${total} ) Dodgebolt`
    : `( ${rodada.numero} / ${total} ) ${rodada.jogo.nome}`;
  const [arquivo] = final ? ["db"] : ICONES[rodada.codigoJogo] || [];
  $("jogoIcone").hidden = false;
  $("jogoIcone").src = `img/jogo-${arquivo}.png`;

  $("jogoTimes").hidden = !final;
  // Banner: img/banner.png na final, img/banner-<sigla>.png nas rodadas. Sem arquivo, fica o nome
  const nomeJogo = final ? "Dodgebolt" : rodada.jogo.nome;
  $("bannerTexto").textContent = nomeJogo;
  $("bannerImg").alt = nomeJogo;
  $("bannerImg").hidden = false;
  $("bannerImg").src = final ? "img/banner.png" : `img/banner-${arquivo}.png`;
  $("jogoInfo").hidden = false;
  if (final) {
    $("jogoInfo").textContent = DESCRICAO_FINAL;
  } else {
    const { regras, recordista, melhorPontuacao, tipoDoRecorde } = rodada.jogo;
    const recorde = recordista
      ? `${tipoDoRecorde}: ${recordista.nome} (${melhorPontuacao})` : "No record yet";
    $("jogoInfo").textContent = `${regras} ${recorde}. Multiplier: ${rodada.multiplicador}x`;
  }
  mostrarRanking(final ? campeonato.times.map(t => ({ time: t.nome, moedas: t.moedas }))
    : rodada.rankingDoJogo);
}

// Barra de jogos: as rodadas do campeonato e, por último, a final
function montarBarraDeJogos() {
  const botoes = campeonato.rodadas.map(r => ({
    rodada: r, nome: r.jogo.nome, icone: ICONES[r.codigoJogo] || ["", "?"],
  }));
  botoes.push({ rodada: null, nome: "Dodgebolt", icone: ["db", "DB"] });

  botoes.forEach(({ rodada, nome, icone: [arquivo, sigla] }) => {
    const b = document.createElement("button");
    b.className = "jogo-btn";
    b.title = nome;
    const img = document.createElement("img");
    img.alt = nome;
    img.onerror = () => img.replaceWith(sigla);
    img.src = `img/jogo-${arquivo}.png`;
    b.appendChild(img);
    b.setAttribute("aria-pressed", !rodada);
    b.onclick = () => {
      $("jogos").querySelectorAll(".jogo-btn").forEach(x => x.setAttribute("aria-pressed", "false"));
      b.setAttribute("aria-pressed", "true");
      mostrarJogo(rodada);
    };
    $("jogos").appendChild(b);
  });
}

async function carregarCampeonato() {
  const resposta = await fetch("/api/campeonato");
  if (!resposta.ok) throw new Error("Could not load MCC AZ.");
  campeonato = await resposta.json();
  $("abaEvento").textContent = `${campeonato.nome} ▾`;
  montarBarraDeJogos();
  mostrarPlacar(campeonato.finalDodgebolt);
  mostrarJogo(null);
  mostrarJogadores();
  montarPalpite();
}
$("bannerImg").onerror = () => { $("bannerImg").hidden = true; };
$("jogoIcone").onerror = () => { $("jogoIcone").hidden = true; };
carregarCampeonato().catch(erro => { ranking.textContent = erro.message; });

// Abas: o quadrado só fica branco quando selecionado
const painel = document.getElementById("painel"); // cinza: ranking individual; branco: previsões
const abas = document.querySelectorAll(".aba");
function atualizarPainel() {
  const previsoes = document.querySelector('[data-aba="previsoes"]').getAttribute("aria-pressed") === "true";
  painel.classList.toggle("previsoes", previsoes);
  document.getElementById("previsoes").hidden = !previsoes;
  document.getElementById("individual").hidden = previsoes;
}
abas.forEach(a => a.onclick = () => {
  a.setAttribute("aria-pressed", a.getAttribute("aria-pressed") !== "true");
  atualizarPainel();
});
atualizarPainel();
