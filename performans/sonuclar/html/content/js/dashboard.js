/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 96.00739941421304, "KoPercent": 3.9926005857869584};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9600739941421305, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "setUp - A hesabını aç (100.000 TL)"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - A bakiyesi işlem geçmişiyle uyuşmalı"], "isController": false}, {"data": [1.0, 500, 1500, "setUp - B hesabını aç (100.000 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Bakiye sorgula"], "isController": false}, {"data": [0.728, 500, 1500, "S2 - Transfer B → A (10 TL)"], "isController": false}, {"data": [0.758, 500, 1500, "S2 - Transfer A → B (10 TL)"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Para yatır (100 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Hesap aç"], "isController": false}, {"data": [1.0, 500, 1500, "tearDown - A bakiyesi"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 6487, 259, 3.9926005857869584, 3.124248496993989, 0, 128, 1.0, 7.0, 17.0, 36.0, 105.35119772634998, 40.7659929455948, 21.48228151644336], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["setUp - A hesabını aç (100.000 TL)", 1, 0, 0.0, 28.0, 28, 28, 28.0, 28.0, 28.0, 28.0, 35.714285714285715, 13.357979910714285, 9.347098214285714], "isController": false}, {"data": ["tearDown - A bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, 100.0, 13.0, 13, 13, 13.0, 13.0, 13.0, 13.0, 76.92307692307693, 11281.775841346154, 14.047475961538462], "isController": false}, {"data": ["setUp - B hesabını aç (100.000 TL)", 1, 0, 0.0, 4.0, 4, 4, 4.0, 4.0, 4.0, 4.0, 250.0, 93.505859375, 65.4296875], "isController": false}, {"data": ["S1 - Bakiye sorgula", 2704, 0, 0.0, 0.7795857988165675, 0, 37, 1.0, 1.0, 2.0, 3.0, 46.17407489626202, 17.56194929219105, 7.845985382763272], "isController": false}, {"data": ["S2 - Transfer B → A (10 TL)", 500, 136, 27.2, 14.530000000000003, 1, 113, 12.0, 27.0, 35.0, 68.99000000000001, 606.0606060606061, 167.36032196969697, 159.2092803030303], "isController": false}, {"data": ["S2 - Transfer A → B (10 TL)", 500, 121, 24.2, 14.888000000000018, 1, 128, 10.0, 31.0, 43.89999999999998, 97.90000000000009, 601.684717208183, 165.51735484356198, 158.05975481347775], "isController": false}, {"data": ["tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)", 1, 1, 100.0, 0.0, 0, 0, 0.0, 0.0, 0.0, 0.0, Infinity, Infinity, Infinity], "isController": false}, {"data": ["S1 - Para yatır (100 TL)", 2728, 0, 0.0, 1.1935483870967762, 0, 9, 1.0, 2.0, 3.0, 5.0, 46.28592758491975, 17.625811498948046, 9.944242254572602], "isController": false}, {"data": ["S1 - Hesap aç", 50, 0, 0.0, 2.9600000000000004, 1, 5, 3.0, 4.0, 4.0, 5.0, 5.040830728904123, 1.9274285777296098, 1.3577753238733743], "isController": false}, {"data": ["tearDown - A bakiyesi", 1, 0, 0.0, 1.0, 1, 1, 1.0, 1.0, 1.0, 1.0, 1000.0, 372.0703125, 169.921875], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["500", 257, 99.22779922779922, 3.961769693232619], "isController": false}, {"data": ["Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=379 (3790.00 TL) gelen=364 (3640.00 TL) beklenen=99850.00 gercek=100070.00 fark=220.00", 1, 0.3861003861003861, 0.015415446277169724], "isController": false}, {"data": ["Toplam bakiye değişti: TUTARLILIK A=100070.00 B=100000.00 toplam=200070.00 (beklenen 200000.00)", 1, 0.3861003861003861, 0.015415446277169724], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 6487, 259, "500", 257, "Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=379 (3790.00 TL) gelen=364 (3640.00 TL) beklenen=99850.00 gercek=100070.00 fark=220.00", 1, "Toplam bakiye değişti: TUTARLILIK A=100070.00 B=100000.00 toplam=200070.00 (beklenen 200000.00)", 1, "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": ["tearDown - A bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, "Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=379 (3790.00 TL) gelen=364 (3640.00 TL) beklenen=99850.00 gercek=100070.00 fark=220.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["S2 - Transfer B → A (10 TL)", 500, 136, "500", 136, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["S2 - Transfer A → B (10 TL)", 500, 121, "500", 121, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)", 1, 1, "Toplam bakiye değişti: TUTARLILIK A=100070.00 B=100000.00 toplam=200070.00 (beklenen 200000.00)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
