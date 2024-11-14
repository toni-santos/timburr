// TODO: Update the script to run for each table
function makeReactiveTable(tableElement) {
    const f = () => {
        const state = {
            selectedRow: null,
            selectedCol: null,
        }
        const ths = tableElement.querySelectorAll(":scope > thead > tr > th");
        const trs = tableElement.querySelectorAll(":scope > tbody > tr");

        function unSelectRow() {
            state.selectedRow.classList.remove("selected-row");
            state.selectedRow = null;
        }

        function selectRow(row) {
            state.selectedRow = row;
            state.selectedRow.classList.add("selected-row");
        }

        for (const tr of trs) {
            tr.addEventListener("click", (e) => {
                debugger;
                let toggling = false;
                if (state.selectedRow) {
                    toggling = state.selectedRow === tr;
                    unSelectRow();
                }
                if (!toggling) {
                    selectRow(tr);
                }
                e.stopPropagation();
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
            th.addEventListener("click", (e) => {
                debugger;
                let oldSelected = state.selectedCol;
                if (oldSelected !== null) {
                    unSelectCol();
                }
                if (th.cellIndex !== oldSelected) {
                    selectCol(th.cellIndex);
                }
                e.stopPropagation();
            });
        }
    }
    f();
}
function main(){
    const tables = document.querySelectorAll("table");
    debugger
    for (const table of tables){
        makeReactiveTable(table);
    }
}

main();