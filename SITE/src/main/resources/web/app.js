const times = [
  ["Red Rabbits", 12313, "#d94040"], ["Green Geckos", 11954, "#2e9e3a"],
  ["Purple Pandas", 10865, "#7a3ad9"], ["Cyan Coyotes", 10634, "#2bb5b5"],
  ["Pink Parrots", 10212, "#e060a0"], ["Lime Llamas", 9032, "#7ac820"],
  ["Yellow Yaks", 8954, "#d9b020"], ["Blue Bats", 8633, "#3a6ad9"],
  ["Aqua Axolotls", 8633, "#2b9ad9"], ["Orange Ocelots", 7742, "#e07820"],
];
const nomes = ["PrinceZam", "Sapnap", "Fruitberries", "Ph1LzA", "Dream", "GeorgeNotFound", "Antfrost", "Smallishbeans",
  "Tubbo", "Purpled", "Aimsey", "Eret", "Quackity", "Karl", "Skeppy", "BadBoyHalo", "Sneegsnag", "Ranboo",
  "Jschlatt", "Hbomb94", "Punz", "Nihachu", "Mefs", "Kinoko", "Cubfan135", "Michael", "Zaquelly", "Bitzel",
  "Callahan", "Fundy", "Awesamdude", "Ludwig", "TapL", "Fitmc", "Wilbur", "Technoblade", "Foolish", "Niki", "Tommy", "Jack"];
const jogadores = times.map((t, ti) => [0, 1, 2, 3].map(pi => ({
  nome: nomes[ti * 4 + pi],
  pronomes: pi % 2 ? "she / her" : "he / him",
  moedas: 2600 - (ti * 4 + pi) * 55,
  pos: ti * 4 + pi + 1,
})));
// [arquivo em img/jogo-*.png, nome do jogo]
const jogos = [
  ["gr", "Grid Runners"], ["rsr", "Rocket Spleef"], ["sot", "Sands of Time"],
  ["ar", "Ace Race"], ["sba", "Sky Battle"], ["md", "Meltdown"],
  ["pkt", "Parkour Tag"], ["rrr", "Railroad Rush"], ["db", "Dodgebolt"],
];
const iconeTime = nome => `img/time-${nome.toLowerCase().replace(" ", "-")}.png`;

const ranking = document.getElementById("ranking");
times.forEach(([nome, moedas, cor], i) => {
  const linha = document.createElement("div");
  linha.className = "time";
  linha.innerHTML = `
    <span class="pos">${i + 1}.</span>
    <img class="time-icone" src="${iconeTime(nome)}" alt="">
    <div class="time-info"><b>${nome}</b><small>${moedas} <span class="moeda"></span></small></div>
    <div class="bolas"></div>`;
  const bolas = linha.querySelector(".bolas");
  jogadores[i].forEach(p => {
    const bola = document.createElement("i");
    bola.title = p.nome;
    bola.onclick = () => selecionar(bola, p, nome);
    bolas.appendChild(bola);
  });
  ranking.appendChild(linha);
});

// Seletor de jogadores: clicar numa bolinha mostra o jogador no card
function selecionar(bola, p, time) {
  ranking.querySelectorAll(".bolas i.on").forEach(x => x.classList.remove("on"));
  bola.classList.add("on");
  document.getElementById("dNome").textContent = p.nome;
  document.getElementById("dPronomes").textContent = `(${p.pronomes})`;
  document.getElementById("dPos").textContent = p.pos;
  document.getElementById("dMoedas").textContent = p.moedas;
  document.getElementById("dTime").textContent = time;
  document.getElementById("dAvatar").innerHTML = `<img src="${iconeTime(time)}" alt="">`;
}

const jogoTimes = document.getElementById("jogoTimes");
// Placar do Dodgebolt: ícone do time, rodadas vencidas e coroa do campeão
[["Red Rabbits", ["ponto", "ponto", "coroa"]], ["Purple Pandas", ["ponto-vazio", "ponto-vazio", "coroa-vazia"]]]
  .forEach(([nome, marcas]) => {
    const imagens = marcas.map(m => `<img class="marca" src="img/${m}.png" alt="">`).join("");
    jogoTimes.insertAdjacentHTML("beforeend",
      `<span><img src="${iconeTime(nome)}" alt="${nome}">${imagens}</span>`);
  });

const barraJogos = document.getElementById("jogos");
jogos.forEach(([arquivo, nome], i) => {
  const b = document.createElement("button");
  b.className = "jogo-btn";
  b.innerHTML = `<img src="img/jogo-${arquivo}.png" alt="${nome}">`;
  b.title = nome;
  b.setAttribute("aria-pressed", i === jogos.length - 1);
  b.onclick = () => {
    barraJogos.querySelectorAll(".jogo-btn").forEach(x => x.setAttribute("aria-pressed", "false"));
    b.setAttribute("aria-pressed", "true");
  };
  barraJogos.appendChild(b);
});

// Abas: o quadrado só fica branco quando selecionado
const painel = document.getElementById("painel");
const abas = document.querySelectorAll(".aba");
function atualizarPainel() {
  const previsoes = document.querySelector('[data-aba="previsoes"]').getAttribute("aria-pressed") === "true";
  painel.hidden = !previsoes;
}
abas.forEach(a => a.onclick = () => {
  a.setAttribute("aria-pressed", a.getAttribute("aria-pressed") !== "true");
  atualizarPainel();
});
atualizarPainel();
