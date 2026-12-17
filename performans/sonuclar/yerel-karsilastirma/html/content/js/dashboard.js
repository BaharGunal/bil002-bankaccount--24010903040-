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

    var data = {"OkPercent": 97.71652479394676, "KoPercent": 2.283475206053236};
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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9771652479394677, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "setUp - A hesabını aç (100.000 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "setUp - B hesabını aç (100.000 TL)"], "isController": false}, {"data": [0.828, 500, 1500, "S2 - Transfer B → A (10 TL)"], "isController": false}, {"data": [0.842, 500, 1500, "S2 - Transfer A → B (10 TL)"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - C bakiyesi = 1.000 + başarılı yatırma × 10"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Hesap aç"], "isController": false}, {"data": [1.0, 500, 1500, "setUp - C hesabını aç (1.000 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "tearDown - A bakiyesi"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - C bakiyesi işlem geçmişiyle uyuşmalı"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - A bakiyesi işlem geçmişiyle uyuşmalı"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Bakiye sorgula"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Para yatır (100 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "S3 - Aynı hesaba para yatır (10 TL)"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 7401, 169, 2.283475206053236, 2.915822186191058, 0, 163, 2.0, 5.0, 8.0, 27.979999999999563, 119.08669627341186, 48.95240305902845, 20.972036383914205], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["setUp - A hesabını aç (100.000 TL)", 1, 0, 0.0, 163.0, 163, 163, 163.0, 163.0, 163.0, 163.0, 6.134969325153374, 2.29462231595092, 1.4259010736196318], "isController": false}, {"data": ["setUp - B hesabını aç (100.000 TL)", 1, 0, 0.0, 6.0, 6, 6, 6.0, 6.0, 6.0, 6.0, 166.66666666666666, 62.33723958333333, 38.736979166666664], "isController": false}, {"data": ["S2 - Transfer B → A (10 TL)", 500, 86, 17.2, 6.597999999999993, 1, 145, 3.0, 18.0, 21.0, 41.91000000000008, 1219.5121951219512, 332.4814214939025, 284.6322408536586], "isController": false}, {"data": ["S2 - Transfer A → B (10 TL)", 500, 79, 15.8, 8.48999999999999, 1, 142, 3.0, 24.0, 31.94999999999999, 99.87000000000012, 1131.2217194570135, 307.8469669117647, 264.02538178733033], "isController": false}, {"data": ["tearDown - C bakiyesi = 1.000 + başarılı yatırma × 10", 1, 1, 100.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 185.05859375, 70.3125], "isController": false}, {"data": ["S1 - Hesap aç", 50, 0, 0.0, 5.279999999999999, 2, 28, 5.0, 8.0, 10.799999999999983, 28.0, 5.15357658214801, 1.9703371405380334, 1.2371603470933827], "isController": false}, {"data": ["setUp - C hesabını aç (1.000 TL)", 1, 0, 0.0, 5.0, 5, 5, 5.0, 5.0, 5.0, 5.0, 200.0, 74.4140625, 46.09375], "isController": false}, {"data": ["tearDown - A bakiyesi", 1, 0, 0.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 185.05859375, 70.3125], "isController": false}, {"data": ["tearDown - C bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, 100.0, 19.0, 19, 19, 19.0, 19.0, 19.0, 19.0, 52.63157894736842, 9469.418174342105, 8.069490131578947], "isController": false}, {"data": ["tearDown - A bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, 100.0, 32.0, 32, 32, 32.0, 32.0, 32.0, 32.0, 31.25, 5140.9912109375, 4.791259765625], "isController": false}, {"data": ["S1 - Bakiye sorgula", 2658, 0, 0.0, 1.29834462001505, 0, 9, 1.0, 2.0, 3.0, 5.0, 45.58082107212676, 17.333339630063108, 6.4098029632678255], "isController": false}, {"data": ["tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)", 1, 1, 100.0, 1.0, 1, 1, 1.0, 1.0, 1.0, 1.0, 1000.0, 372.0703125, 140.625], "isController": false}, {"data": ["S1 - Para yatır (100 TL)", 2685, 0, 0.0, 2.3050279329608916, 0, 74, 2.0, 3.0, 5.0, 16.0, 45.540893517419185, 17.34025373465009, 8.449970476864888], "isController": false}, {"data": ["S3 - Aynı hesaba para yatır (10 TL)", 1000, 0, 0.0, 3.9019999999999966, 1, 25, 3.0, 7.0, 10.0, 15.990000000000009, 3937.0078740157483, 1460.6529896653542, 726.6547736220473], "isController": false}]}, function(index, item){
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
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=421 (4210.00 TL) gelen=414 (4140.00 TL) beklenen=99930.00 gercek=99960.00 fark=30.00", 1, 0.591715976331361, 0.013511687609782462], "isController": false}, {"data": ["C bakiyesi işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS C: yatirma=1000 (10000.00 TL) beklenen=11000.00 gercek=2750.00 fark=-8250.00", 1, 0.591715976331361, 0.013511687609782462], "isController": false}, {"data": ["500", 165, 97.63313609467455, 2.2294284556141064], "isController": false}, {"data": ["Toplam bakiye değişti: TUTARLILIK A=99960.00 B=100090.00 toplam=200050.00 (beklenen 200000.00)", 1, 0.591715976331361, 0.013511687609782462], "isController": false}, {"data": ["Bakiye başarılı yatırmalarla uyuşmuyor (kayıp g&uuml;ncelleme): YATIRMA C: basarili=1000 beklenen=11000.00 gercek=2750.00 fark=-8250.00", 1, 0.591715976331361, 0.013511687609782462], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 7401, 169, "500", 165, "Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=421 (4210.00 TL) gelen=414 (4140.00 TL) beklenen=99930.00 gercek=99960.00 fark=30.00", 1, "C bakiyesi işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS C: yatirma=1000 (10000.00 TL) beklenen=11000.00 gercek=2750.00 fark=-8250.00", 1, "Toplam bakiye değişti: TUTARLILIK A=99960.00 B=100090.00 toplam=200050.00 (beklenen 200000.00)", 1, "Bakiye başarılı yatırmalarla uyuşmuyor (kayıp g&uuml;ncelleme): YATIRMA C: basarili=1000 beklenen=11000.00 gercek=2750.00 fark=-8250.00", 1], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["S2 - Transfer B → A (10 TL)", 500, 86, "500", 86, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["S2 - Transfer A → B (10 TL)", 500, 79, "500", 79, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["tearDown - C bakiyesi = 1.000 + başarılı yatırma × 10", 1, 1, "Bakiye başarılı yatırmalarla uyuşmuyor (kayıp g&uuml;ncelleme): YATIRMA C: basarili=1000 beklenen=11000.00 gercek=2750.00 fark=-8250.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["tearDown - C bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, "C bakiyesi işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS C: yatirma=1000 (10000.00 TL) beklenen=11000.00 gercek=2750.00 fark=-8250.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["tearDown - A bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, "Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=421 (4210.00 TL) gelen=414 (4140.00 TL) beklenen=99930.00 gercek=99960.00 fark=30.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)", 1, 1, "Toplam bakiye değişti: TUTARLILIK A=99960.00 B=100090.00 toplam=200050.00 (beklenen 200000.00)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
