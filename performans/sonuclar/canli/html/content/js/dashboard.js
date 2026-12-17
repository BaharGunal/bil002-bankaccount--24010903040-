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

    var data = {"OkPercent": 99.59777227722772, "KoPercent": 0.40222772277227725};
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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9959003712871287, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.5, 500, 1500, "setUp - A hesabını aç (100.000 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "setUp - B hesabını aç (100.000 TL)"], "isController": false}, {"data": [0.974, 500, 1500, "S2 - Transfer B → A (10 TL)"], "isController": false}, {"data": [0.982, 500, 1500, "S2 - Transfer A → B (10 TL)"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - C bakiyesi = 1.000 + başarılı yatırma × 10"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Hesap aç"], "isController": false}, {"data": [1.0, 500, 1500, "setUp - C hesabını aç (1.000 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "tearDown - A bakiyesi"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - C bakiyesi işlem geçmişiyle uyuşmalı"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - A bakiyesi işlem geçmişiyle uyuşmalı"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Bakiye sorgula"], "isController": false}, {"data": [0.0, 500, 1500, "tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)"], "isController": false}, {"data": [1.0, 500, 1500, "S1 - Para yatır (100 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "S3 - Aynı hesaba para yatır (10 TL)"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 6464, 26, 0.40222772277227725, 119.16847153465334, 98, 1091, 111.0, 138.0, 156.0, 256.0, 88.20479231482997, 81.69212360047895, 18.11092750037525], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["setUp - A hesabını aç (100.000 TL)", 1, 0, 0.0, 1091.0, 1091, 1091, 1091.0, 1091.0, 1091.0, 1091.0, 0.9165902841429882, 0.8172333295142071, 0.2380986480293309], "isController": false}, {"data": ["setUp - B hesabını aç (100.000 TL)", 1, 0, 0.0, 210.0, 210, 210, 210.0, 210.0, 210.0, 210.0, 4.761904761904763, 4.2596726190476195, 1.2369791666666667], "isController": false}, {"data": ["S2 - Transfer B → A (10 TL)", 500, 13, 2.6, 121.35999999999999, 101, 290, 115.0, 142.0, 152.0, 235.85000000000014, 76.76953784738217, 59.44691146553048, 20.017057231690465], "isController": false}, {"data": ["S2 - Transfer A → B (10 TL)", 500, 9, 1.8, 128.70800000000003, 100, 422, 114.0, 159.0, 252.95, 278.98, 75.25586995785672, 58.232022078190845, 19.62238015502709], "isController": false}, {"data": ["tearDown - C bakiyesi = 1.000 + başarılı yatırma × 10", 1, 1, 100.0, 121.0, 121, 121, 121.0, 121.0, 121.0, 121.0, 8.264462809917356, 7.279829545454546, 1.3881714876033058], "isController": false}, {"data": ["S1 - Hesap aç", 50, 0, 0.0, 248.20000000000005, 212, 368, 245.0, 273.9, 287.45, 368.0, 4.95000495000495, 4.443016161766161, 1.3236429252054251], "isController": false}, {"data": ["setUp - C hesabını aç (1.000 TL)", 1, 0, 0.0, 137.0, 137, 137, 137.0, 137.0, 137.0, 137.0, 7.299270072992701, 6.500912408759124, 1.8818430656934304], "isController": false}, {"data": ["tearDown - A bakiyesi", 1, 0, 0.0, 233.0, 233, 233, 233.0, 233.0, 233.0, 233.0, 4.291845493562231, 3.767938572961373, 0.720895922746781], "isController": false}, {"data": ["tearDown - C bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, 100.0, 492.0, 492, 492, 492.0, 492.0, 492.0, 492.0, 2.032520325203252, 367.6460080030488, 0.36720337906504064], "isController": false}, {"data": ["tearDown - A bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, 100.0, 289.0, 289, 289, 289.0, 289.0, 289.0, 289.0, 3.4602076124567476, 671.4830233564014, 0.6251351643598616], "isController": false}, {"data": ["S1 - Bakiye sorgula", 2191, 0, 0.0, 114.00821542674569, 98, 425, 110.0, 129.79999999999995, 139.4000000000001, 187.07999999999993, 37.66546329723225, 33.361033662111055, 6.326620788206979], "isController": false}, {"data": ["tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)", 1, 1, 100.0, 105.0, 105, 105, 105.0, 105.0, 105.0, 105.0, 9.523809523809526, 8.314732142857142, 1.599702380952381], "isController": false}, {"data": ["S1 - Para yatır (100 TL)", 2215, 0, 0.0, 116.10925507900681, 99, 478, 111.0, 134.0, 145.0, 198.52000000000044, 37.62463691800717, 33.43524334455844, 8.00993246887262], "isController": false}, {"data": ["S3 - Aynı hesaba para yatır (10 TL)", 1000, 0, 0.0, 123.20899999999993, 100, 317, 113.0, 144.89999999999998, 212.8499999999998, 260.98, 355.1136363636364, 311.9846690784801, 75.2535733309659], "isController": false}]}, function(index, item){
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
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["Toplam bakiye değişti: TUTARLILIK A=100130.00 B=100080.00 toplam=200210.00 (beklenen 200000.00)", 1, 3.8461538461538463, 0.01547029702970297], "isController": false}, {"data": ["Bakiye başarılı yatırmalarla uyuşmuyor (kayıp g&uuml;ncelleme): YATIRMA C: basarili=1000 beklenen=11000.00 gercek=7500.00 fark=-3500.00", 1, 3.8461538461538463, 0.01547029702970297], "isController": false}, {"data": ["500/Internal Server Error", 22, 84.61538461538461, 0.34034653465346537], "isController": false}, {"data": ["Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=491 (4910.00 TL) gelen=487 (4870.00 TL) beklenen=99960.00 gercek=100130.00 fark=170.00", 1, 3.8461538461538463, 0.01547029702970297], "isController": false}, {"data": ["C bakiyesi işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS C: yatirma=1000 (10000.00 TL) beklenen=11000.00 gercek=7500.00 fark=-3500.00", 1, 3.8461538461538463, 0.01547029702970297], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 6464, 26, "500/Internal Server Error", 22, "Toplam bakiye değişti: TUTARLILIK A=100130.00 B=100080.00 toplam=200210.00 (beklenen 200000.00)", 1, "Bakiye başarılı yatırmalarla uyuşmuyor (kayıp g&uuml;ncelleme): YATIRMA C: basarili=1000 beklenen=11000.00 gercek=7500.00 fark=-3500.00", 1, "Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=491 (4910.00 TL) gelen=487 (4870.00 TL) beklenen=99960.00 gercek=100130.00 fark=170.00", 1, "C bakiyesi işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS C: yatirma=1000 (10000.00 TL) beklenen=11000.00 gercek=7500.00 fark=-3500.00", 1], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["S2 - Transfer B → A (10 TL)", 500, 13, "500/Internal Server Error", 13, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["S2 - Transfer A → B (10 TL)", 500, 9, "500/Internal Server Error", 9, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["tearDown - C bakiyesi = 1.000 + başarılı yatırma × 10", 1, 1, "Bakiye başarılı yatırmalarla uyuşmuyor (kayıp g&uuml;ncelleme): YATIRMA C: basarili=1000 beklenen=11000.00 gercek=7500.00 fark=-3500.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["tearDown - C bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, "C bakiyesi işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS C: yatirma=1000 (10000.00 TL) beklenen=11000.00 gercek=7500.00 fark=-3500.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["tearDown - A bakiyesi işlem geçmişiyle uyuşmalı", 1, 1, "Bakiye işlem ge&ccedil;mişiyle uyuşmuyor (kayıp g&uuml;ncelleme): GECMIS A: giden=491 (4910.00 TL) gelen=487 (4870.00 TL) beklenen=99960.00 gercek=100130.00 fark=170.00", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)", 1, 1, "Toplam bakiye değişti: TUTARLILIK A=100130.00 B=100080.00 toplam=200210.00 (beklenen 200000.00)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
