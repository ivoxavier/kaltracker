/*
 * 2022-2023  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 *
 * kaltracker is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */


import QtQuick 2.9
import QtQuick.Window 2.0
import Lomiri.Components 1.3
import QtQuick.Layouts 1.3
import QtMultimedia 5.12
import QZXing 3.3
import QtQuick.Controls 2.2 as QQC2
import InternetChecker 0.1
import "../components"
import "../theme"
import "../plugins"

Page {   
    id: scan_page
    objectName: 'ScanPage'
    
    property int meal_scan_page: 0

    property bool showResult: false
    property bool isLoading: false
    property bool isCodeEmpty: false
    property bool noInternet: false
    

    property string bar_code_founded: ""
    property string productImageUrl: ""
    property string productQuantity: ""

    property double baseCal: 0.0
    property double baseFat: 0.0
    property double baseProtein: 0.0
    property double baseCarbo: 0.0
    property double baseFiber: 0.0
    property double baseSalt: 0.0
    property double parsedPackageGrams: 0.0
    property double currentGrams: 100.0
    property bool isGramsValid: true

    function formatGramsValue(val) {
        if (!isFinite(val) || val <= 0) return "";
        if (Math.abs(val - Math.round(val)) < 0.05) {
            return String(Math.round(val));
        }
        return Number(val).toFixed(1);
    }

    function formatMacroValue(val) {
        if (!isFinite(val) || val <= 0) return "0";
        if (Math.abs(val - Math.round(val)) < 0.05) {
            return String(Math.round(val));
        }
        return Number(val).toFixed(1);
    }

    function parsePackageGrams(quantityStr) {
        if (!quantityStr) return 0.0;
        var match = /(?:^|[\s,(x×])(\d+(?:[.,]\d+)?)\s*(kg|g|gr|ml|cl|l)(?=$|[\s,);/])/i.exec(quantityStr);
        if (!match) return 0.0;
        var value = parseFloat(match[1].replace(",", "."));
        if (isNaN(value) || value <= 0) return 0.0;
        var unit = match[2].toLowerCase();
        var grams = value;
        if (unit === "kg" || unit === "l") {
            grams = value * 1000.0;
        } else if (unit === "cl") {
            grams = value * 10.0;
        }
        if (grams <= 0 || grams > 100000) return 0.0;
        return Math.round(grams * 10) / 10;
    }

    function applyGrams(grams) {
        var valid = isFinite(grams) && grams > 0 && grams <= 100000;
        isGramsValid = valid;
        if (!valid) {
            currentGrams = 0.0;
            logical_fields.ingestion.cal = 0;
            logical_fields.ingestion.fat = 0.0;
            logical_fields.ingestion.protein = 0.0;
            logical_fields.ingestion.carbo = 0.0;
            logical_fields.ingestion.fiber = 0.0;
            logical_fields.ingestion.salt = 0.0;
            return;
        }
        currentGrams = grams;
        var factor = grams / 100.0;
        logical_fields.ingestion.cal = Math.round(baseCal * factor);
        logical_fields.ingestion.fat = Math.round(baseFat * factor * 10) / 10;
        logical_fields.ingestion.protein = Math.round(baseProtein * factor * 10) / 10;
        logical_fields.ingestion.carbo = Math.round(baseCarbo * factor * 10) / 10;
        logical_fields.ingestion.fiber = Math.round(baseFiber * factor * 10) / 10;
        logical_fields.ingestion.salt = Math.round(baseSalt * factor * 10) / 10;
        logical_fields.ingestion.quantity = formatGramsValue(grams) + " g";
    }

    function setGramsFromPreset(grams) {
        grams_input.text = formatGramsValue(grams);
        applyGrams(grams);
    }


    header: PageHeader {
       title: showResult ? 
              (noInternet ? i18n.tr("No Internet") : (isCodeEmpty ? i18n.tr("Not Found") : i18n.tr("Product Found"))) : 
              (swipe_view.currentIndex === 0 ? i18n.tr("Reading Bar Code...") : i18n.tr("Manual search"))

       trailingActionBar.actions: [
            Action {
                iconName: swipe_view.currentIndex === 0 ? "find" : "camera-app"
                text: swipe_view.currentIndex === 0 ? i18n.tr("Manual") : i18n.tr("Camera")
                visible: !showResult
                onTriggered: {
                    swipe_view.currentIndex = (swipe_view.currentIndex === 0) ? 1 : 0;
                }
            }
        ]
    }


    InternetChecker {
        id: internetChecker
        onInternetStatusChanged: {
            if (isConnected) {
                openFoodFactsService.fetchProduct(bar_code_founded);
            } else {
                isLoading = false
                noInternet = true
            }
        }
    }

    Connections {
        target: openFoodFactsService
        
        function onProductFound(productData) { 
            logical_fields.ingestion.product_name = productData.product_name
            logical_fields.ingestion.brands = productData.brands || ""
            logical_fields.ingestion.image_url = productData.image_url || ""
            logical_fields.ingestion.nutriscore = productData.nutriscore
            logical_fields.ingestion.nova_groups = productData.nova_groups === "" ? "0" : productData.nova_groups
            logical_fields.ingestion.quantity_portions = 1
            logical_fields.ingestion.size_portions = 1

            baseCal = Number(productData.cal) || 0.0
            baseFat = Number(productData.fat) || 0.0
            baseProtein = Number(productData.protein) || 0.0
            baseCarbo = Number(productData.carbo) || 0.0
            baseFiber = Number(productData.fiber) || 0.0
            baseSalt = Number(productData.salt) || 0.0
            
            productImageUrl = productData.image_url;
            productQuantity = productData.quantity;
            parsedPackageGrams = parsePackageGrams(productQuantity);

            grams_input.text = "100";
            applyGrams(100.0);

            isLoading = false
            isCodeEmpty = false
        }
        
        function onProductNotFound() {
            isLoading = false
            isCodeEmpty = true
        }
        
        function onNetworkError(errorString) {
            isLoading = false
            noInternet = true
            console.log("API Error: " + errorString)
        }
    }


    function processBarcode(code) {
        barCodeReader.is_reading = false;
        bar_code_founded = code;

        baseCal = 0.0;
        baseFat = 0.0;
        baseProtein = 0.0;
        baseCarbo = 0.0;
        baseFiber = 0.0;
        baseSalt = 0.0;
        parsedPackageGrams = 0.0;
        currentGrams = 100.0;
        isGramsValid = true;
        grams_input.text = "100";
        
        showResult = true;
        isLoading = true;
        noInternet = false;
        isCodeEmpty = false;
        
        internetChecker.checkInternetConnection();
    }

    function resetScanner() {
        showResult = false;
        grams_input.text = "100";
        parsedPackageGrams = 0.0;
        currentGrams = 100.0;
        isGramsValid = true;
        if (swipe_view.currentIndex === 0) {
            barCodeReader.is_reading = true;
        }
    }


    QQC2.SwipeView {
        id: swipe_view
        currentIndex: 0
        visible: !showResult
        
        anchors.top: parent.header.bottom
        anchors.left: parent.left
        anchors.right: parent.right
        anchors.bottom: parent.bottom
        
        interactive: false
        clip: true
        
        onCurrentIndexChanged: {
            if (!showResult) {
                barCodeReader.is_reading = (currentIndex === 0);
            }
        }
            
        Item {
            width: swipe_view.width; height: swipe_view.height
            BarCodeReader { id: barCodeReader; anchors.fill: parent }
        }

        Item {
            width: swipe_view.width; height: swipe_view.height
            ManualCodeSearch { id: manualSearch; anchors.fill: parent }
        }
    }

    Flickable {
        id: resultView
        visible: showResult
        
        anchors.top: parent.header.bottom
        anchors.left: parent.left
        anchors.right: parent.right
        anchors.bottom: parent.bottom
        contentWidth: width
        contentHeight: Math.max(height, result_col.implicitHeight + units.gu(6))
        clip: true
        interactive: true
        
        ColumnLayout {
            id: result_col
            anchors.horizontalCenter: parent.horizontalCenter
            y: Math.max(units.gu(2), (resultView.height - implicitHeight) / 2)
            width: resultView.width - units.gu(6)
            spacing: units.gu(2)


            ActivityIndicator {
                Layout.alignment: Qt.AlignCenter
                running: isLoading
                visible: running
            }


            ColumnLayout {
                Layout.fillWidth: true
                visible: !isLoading && !isCodeEmpty && !noInternet
                spacing: units.gu(1.5)

                Image {
                    Layout.alignment: Qt.AlignCenter
                    Layout.preferredHeight: units.gu(15)
                    Layout.preferredWidth: units.gu(15)
                    source: productImageUrl !== "" ? productImageUrl : "../../assets/apple-fruit-svgrepo-com.svg"
                    fillMode: Image.PreserveAspectFit
                    asynchronous: true
                    
                    Rectangle {
                        anchors.fill: parent
                        color: "transparent"
                        border.color: LomiriColors.ash
                        border.width: 1
                        radius: units.gu(1)
                        visible: productImageUrl !== ""
                    }
                }

                Label {
                    Layout.fillWidth: true
                    horizontalAlignment: Text.AlignHCenter
                    wrapMode: Text.WrapAtWordBoundaryOrAnywhere
                    text: logical_fields.ingestion.product_name !== "" ? 
                          logical_fields.ingestion.product_name : i18n.tr("Unknown Product Name")
                    font.weight: Font.Bold
                    font.pixelSize: units.gu(2.4)
                    color: app_style.label.labelColor
                }

                Label {
                    Layout.fillWidth: true
                    horizontalAlignment: Text.AlignHCenter
                    text: productQuantity !== "" ? productQuantity : i18n.tr("N/A")
                    color: LomiriColors.ash
                    font.pixelSize: units.gu(1.5)
                }

                RowLayout {
                    Layout.alignment: Qt.AlignCenter
                    spacing: units.gu(3)
                    
                    Label {
                        text: "🔥 " + Math.round(logical_fields.ingestion.cal) + " kcal"
                        font.weight: Font.DemiBold
                        color: app_style.label.labelColor
                    }
                    Label {
                        text: "🥩 " + formatMacroValue(logical_fields.ingestion.protein) + "g"
                        color: app_style.label.labelColor
                    }
                    Label {
                        text: "🌾 " + formatMacroValue(logical_fields.ingestion.carbo) + "g"
                        color: app_style.label.labelColor
                    }
                }

                Label {
                    Layout.fillWidth: true
                    horizontalAlignment: Text.AlignHCenter
                    text: isGramsValid
                          ? i18n.tr("Values for %1g").arg(formatGramsValue(currentGrams))
                          : i18n.tr("Enter a valid weight in grams")
                    color: isGramsValid ? app_style.label.secondaryColor : app_style.label.labelError.labelColor
                    font.pixelSize: units.gu(1.3)
                }

                LomiriShape {
                    Layout.fillWidth: true
                    Layout.preferredHeight: grams_card_col.implicitHeight + units.gu(3)
                    Layout.topMargin: units.gu(0.5)
                    radius: "large"
                    aspect: LomiriShape.DropShadow
                    backgroundColor: app_style.shape.shapeColor

                    ColumnLayout {
                        id: grams_card_col
                        anchors {
                            left: parent.left
                            right: parent.right
                            verticalCenter: parent.verticalCenter
                            leftMargin: units.gu(2)
                            rightMargin: units.gu(2)
                        }
                        spacing: units.gu(1.2)

                        Label {
                            Layout.fillWidth: true
                            text: i18n.tr("Adjust grams (base: 100g)")
                            font.pixelSize: units.gu(1.4)
                            font.weight: Font.DemiBold
                            color: app_style.label.secondaryColor
                        }

                        RowLayout {
                            Layout.fillWidth: true
                            spacing: units.gu(1.2)

                            LomiriShape {
                                Layout.fillWidth: true
                                Layout.preferredHeight: units.gu(4.8)
                                radius: "large"
                                aspect: LomiriShape.Inset
                                backgroundColor: app_style.shape.textInput.shapeColor

                                TextField {
                                    id: grams_input
                                    anchors.fill: parent
                                    text: "100"
                                    placeholderText: "100"
                                    horizontalAlignment: TextField.AlignHCenter
                                    verticalAlignment: TextField.AlignVCenter
                                    inputMethodHints: Qt.ImhFormattedNumbersOnly
                                    validator: RegExpValidator { regExp: /^\d{0,5}([.,]\d{0,2})?$/ }
                                    color: app_style.label.labelColor
                                    onTextChanged: {
                                        var normalized = text.replace(",", ".").trim();
                                        if (normalized === "") {
                                            applyGrams(0);
                                        } else {
                                            var parsed = parseFloat(normalized);
                                            applyGrams(isNaN(parsed) ? 0 : parsed);
                                        }
                                    }
                                }
                            }

                            Label {
                                text: "g"
                                font.pixelSize: units.gu(2)
                                font.weight: Font.DemiBold
                                color: app_style.label.labelColor
                            }
                        }

                        RowLayout {
                            Layout.fillWidth: true
                            spacing: units.gu(1)
                            visible: parsedPackageGrams > 0 && Math.abs(parsedPackageGrams - 100) > 0.01

                            Rectangle {
                                Layout.fillWidth: true
                                Layout.preferredHeight: units.gu(4.2)
                                radius: units.gu(1)
                                property bool isActive: Math.abs(currentGrams - parsedPackageGrams) < 0.05
                                color: isActive
                                       ? app_style.button.confirmButton.buttonColor
                                       : app_style.shape.textInput.shapeColor

                                Label {
                                    anchors.centerIn: parent
                                    text: i18n.tr("Package (%1g)").arg(formatGramsValue(parsedPackageGrams))
                                    font.pixelSize: units.gu(1.4)
                                    font.weight: parent.isActive ? Font.DemiBold : Font.Normal
                                    color: parent.isActive ? "white" : app_style.label.labelColor
                                }

                                MouseArea {
                                    anchors.fill: parent
                                    onClicked: setGramsFromPreset(parsedPackageGrams)
                                }
                            }

                            Rectangle {
                                Layout.fillWidth: true
                                Layout.preferredHeight: units.gu(4.2)
                                radius: units.gu(1)
                                property bool isActive: Math.abs(currentGrams - 100) < 0.05
                                color: isActive
                                       ? app_style.button.confirmButton.buttonColor
                                       : app_style.shape.textInput.shapeColor

                                Label {
                                    anchors.centerIn: parent
                                    text: "100g"
                                    font.pixelSize: units.gu(1.4)
                                    font.weight: parent.isActive ? Font.DemiBold : Font.Normal
                                    color: parent.isActive ? "white" : app_style.label.labelColor
                                }

                                MouseArea {
                                    anchors.fill: parent
                                    onClicked: setGramsFromPreset(100)
                                }
                            }
                        }
                    }
                }
                
                Label {
                    Layout.fillWidth: true
                    horizontalAlignment: Text.AlignHCenter
                    text: i18n.tr("Code: %1").arg(bar_code_founded)
                    color: LomiriColors.ash
                    font.pixelSize: units.gu(1.2)
                    Layout.topMargin: units.gu(0.5)
                }
            }


            Label {
                Layout.fillWidth: true
                horizontalAlignment: Text.AlignHCenter
                wrapMode: Text.WrapAtWordBoundaryOrAnywhere
                visible: noInternet
                color: LomiriColors.red
                text: i18n.tr("Please check your internet connection and try again.")
            }

            Label {
                Layout.fillWidth: true
                horizontalAlignment: Text.AlignHCenter
                wrapMode: Text.WrapAtWordBoundaryOrAnywhere
                visible: isCodeEmpty && !noInternet
                color: app_style.label.labelColor
                text: i18n.tr("Product not in OpenFoodFacts database.\nYou can enter the details manually.")
            }


            Item { Layout.preferredHeight: units.gu(1) }

            Button {
                Layout.alignment: Qt.AlignCenter
                Layout.preferredWidth: parent.width * 0.8
                text: i18n.tr("Confirm & Next")
                color: LomiriColors.green
                visible: !noInternet && !isCodeEmpty && !isLoading
                enabled: isGramsValid
                opacity: enabled ? 1.0 : 0.45
                onClicked: {
                    page_stack.pop(scan_page)  
                    page_stack.push(set_food_page)    
                }
            }
            
            Button {
                Layout.alignment: Qt.AlignCenter
                Layout.preferredWidth: parent.width * 0.8
                text: i18n.tr("Enter Manually")
                color: app_style.button.actionButton.buttonColor
                visible: isCodeEmpty || noInternet
                onClicked: {
                    page_stack.pop(scan_page)  

                }
            } 


            Button {
                Layout.alignment: Qt.AlignCenter
                Layout.preferredWidth: parent.width * 0.8
                text: i18n.tr("Scan Again / Cancel")
                color: "transparent"
                visible: !isLoading
                onClicked: {
                    resetScanner();
                }
            }    
        }
    }
}
