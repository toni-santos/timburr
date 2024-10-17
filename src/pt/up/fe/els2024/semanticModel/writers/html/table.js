// TODO: Update the script to run for each table
const state = {
    selectedRow: null,
    selectedCol: null,
}
const trs = document.querySelectorAll("tr");
const ths = document.querySelectorAll("th");

function unSelectRow() {
    state.selectedRow.classList.remove("selected-row");
    state.selectedRow = null;
}

function selectRow(row) {
    state.selectedRow = row;
    state.selectedRow.classList.add("selected-row");
}

for (const tr of trs) {
    tr.addEventListener("click", () => {
        if (state.selectedRow) {
            unSelectRow();
        }
        selectRow(tr);
    })
}

function unSelectCol() {
    for (const tr of trs) {
        tr.children.item(state.selectedCol).classList.remove("selected-col");
    }
    state.selectedCol = null;
}

function selectCol(colNumber) {
    state.selectedCol = colNumber;
    for (const tr of trs) {
        tr.children.item(state.selectedCol).classList.add("selected-col");
    }
}

for (const th of ths) {
    th.addEventListener("click", () => {
        let oldSelected = state.selectedCol;
        if (oldSelected !== null) {
            unSelectCol();
        }
        if (th.cellIndex !== oldSelected) {
            selectCol(th.cellIndex);
        }
    });
}
