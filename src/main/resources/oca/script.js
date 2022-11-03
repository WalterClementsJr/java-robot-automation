(function () {
  const skipBtn = document.createElement("button");
  skipBtn.setAttribute("id", "myBtn");
  skipBtn.textContent = "Boom";
  skipBtn.style.backgroundColor = "#fff";
  skipBtn.style.fontSize = "30px";
  skipBtn.style.cursor = "pointer";
  skipBtn.style.cssText =
    "position: fixed; top: 50%; left: 50%; width: 100px; height: 90px; line-height: 90px; text-align: center; margin-top: -70px; margin-left: -60px;";

  document.querySelector("#MainApp").appendChild(skipBtn);
  skipBtn.style.zIndex = "100000";

  skipBtn.addEventListener("click", (async) => {
    console.log("extract video is clicked");

    navigator.clipboard.writeText(skipBtn.textContent);
  });
})();

var documentName = document.title;
var datas = [];
var data = { answers: {} };
var map = new Map();
var cols = [
  "id",
  "trainingUnit",
  "trainingContent",
  "question",
  "type",
  "answer",
  "A",
  "B",
  "C",
  "D",
  "E",
  "F",
  "G",
  "H",
  "I",
  "J",
  "explanation",
];
for (let i = 0; i < cols.length; i++) {
  map.set(i, cols[i]);
}

function readFormulaBar() {
  const bar = document.querySelector("div[aria-label='formula bar']");
  let content = "";

  bar.querySelectorAll("div").forEach((e) => {
    console.log(e.innerText);
    content += e.innerText + "\n";
  });
  return content;
}

function setClipboard() {
  const myBtn = document.querySelector("#myBtn");
  myBtn.textContent = readFormulaBar();
}

function sendData(obj) {
  fetch("http://localhost:9898/office", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(obj),
  })
    .then((response) => response.json())
    .then((data) => {
      console.log("Success:", data);
    })
    .catch((error) => {
      console.error("Error:", error);
    });
}

