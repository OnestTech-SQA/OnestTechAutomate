package utils;

import org.testng.annotations.DataProvider;

import java.util.ArrayList;
import java.util.List;

public class dataProvider {
    public static List<String> binProvider(String providerName) {
        List<String> bin = new ArrayList<>();
        switch (providerName) {
            case "ebl":
                bin.add("1");
                bin.add("0");
                bin.add("5");
                bin.add("6");
                bin.add("7");
                bin.add("8");
                break;
            case "brac":
                bin.add("5");
                bin.add("4");
                bin.add("5");
                bin.add("6");
                bin.add("1");
                bin.add("0");
                break;
            case "sebl":
                bin.add("4");
                bin.add("6");
                bin.add("3");
                bin.add("7");
                bin.add("2");
                bin.add("9");
                break;
        }

        return bin;
    }

    @DataProvider(name = "umrah_holiday_paymentGateway")
    public Object[][] paymentgateway() {
        return new Object[][]{
                {"visa"},
                {"bkash"},
                {"master"},
                {"sebl"},
        };
    }

    @DataProvider(name = "flight_domestic")
    public Object[][] createData() {
        return new Object[][]{
                {"oneway", "1", "economy", "visa", "usbangla", 30, 0, 101},
                {"roundtrip", "4", "economy", "bkash", "travelportsoap", 31, 34, 102},
                {"oneway", "1", "economy", "visa", "sabre", 32, 0, 103},
                {"roundtrip", "4", "economy", "master", "novoair", 33, 36, 104},
                {"oneway", "1", "economy", "sebl", "airastra", 34, 0, 105},
                {"roundtrip", "4", "economy/premiumeconomy", "visa", "usbangla", 35, 38, 106},
                {"oneway", "1", "economy/premiumeconomy", "bkash", "travelportsoap", 36, 0, 107},
                {"roundtrip", "4", "economy/premiumeconomy", "visa", "sabre", 37, 40, 108},
                {"oneway", "1", "economy/premiumeconomy", "master", "novoair", 38, 0, 109},
                {"roundtrip", "4", "economy/premiumeconomy", "sebl", "airastra", 39, 42, 110}
        };
    }

    @DataProvider(name = "flight_international")
    public Object[][] createData1() {
        return new Object[][]{
                {"oneway", "1", "economy", "visa", "sabre", 28, 0, 201},
                {"roundtrip", "1", "economy", "master", "travelportsoap", 31, 33, 202},
                {"oneway", "4", "economy", "bkash", "sabre", 32, 0, 203},
                {"roundtrip", "1", "economy", "sebl", "indigo", 33, 35, 204},
                {"oneway", "4", "economy", "visa", "jazeera", 34, 0, 205},
                {"roundtrip", "1", "economy", "master", "b2bsupplier", 35, 37, 206},
                {"oneway", "4", "economy/premiumeconomy", "bkash", "usbangla", 36, 0, 207},
                {"roundtrip", "1", "economy/premiumeconomy", "sebl", "travelportsoap", 37, 39, 208},
                {"oneway", "4", "economy/premiumeconomy", "visa", "sabre", 38, 0, 209},
                {"roundtrip", "1", "economy/premiumeconomy", "master", "indigo", 39, 41, 210},
                {"oneway", "4", "economy/premiumeconomy", "bkash", "jazeera", 40, 0, 211},
                {"roundtrip", "1", "economy/premiumeconomy", "sebl", "b2bsupplier", 41, 43, 212},
                {"oneway", "4", "premiumeconomy", "visa", "usbangla", 42, 0, 213},
                {"roundtrip", "1", "premiumeconomy", "master", "travelportsoap", 43, 45, 214},
                {"oneway", "4", "premiumeconomy", "bkash", "sabre", 44, 0, 215},
                {"roundtrip", "1", "premiumeconomy", "sebl", "indigo", 45, 47, 216},
                {"oneway", "4", "premiumeconomy", "visa", "jazeera", 46, 0, 217},
                {"roundtrip", "1", "premiumeconomy", "master", "b2bsupplier", 47, 49, 218},
                {"oneway", "4", "first/business", "bkash", "usbangla", 48, 0, 219},
                {"roundtrip", "1", "first/business", "sebl", "travelportsoap", 49, 51, 220},
                {"oneway", "4", "first/business", "visa", "sabre", 50, 0, 221},
                {"roundtrip", "1", "first/business", "master", "indigo", 51, 53, 222},
                {"oneway", "4", "first/business", "bkash", "jazeera", 52, 0, 223},
                {"roundtrip", "1", "first/business", "sebl", "b2bsupplier", 53, 55, 224},
                {"oneway", "4", "business", "visa", "usbangla", 54, 0, 225},
                {"roundtrip", "1", "business", "master", "travelportsoap", 55, 57, 226},
                {"oneway", "4", "business", "bkash", "sabre", 56, 0, 227},
                {"roundtrip", "1", "business", "sebl", "indigo", 57, 59, 228},
                {"oneway", "4", "business", "visa", "jazeera", 58, 0, 229},
                {"roundtrip", "1", "business", "master", "b2bsupplier", 59, 61, 230},
                {"oneway", "4", "first", "bkash", "usbangla", 60, 0, 231},
                {"roundtrip", "1", "first", "sebl", "travelportsoap", 61, 63, 232},
                {"oneway", "4", "first", "visa", "sabre", 62, 0, 233},
                {"roundtrip", "1", "first", "master", "indigo", 63, 65, 234},
                {"oneway", "4", "first", "bkash", "jazeera", 64, 0, 235},
                {"roundtrip", "1", "first", "sebl", "b2bsupplier", 65, 67, 236},
                {"multicity", "1", "economy", "visa", "travelportsoap", 50, 54, 237},
                {"multicity", "4", "economy", "master", "sabre", 51, 55, 238},
                {"multicity", "1", "economy/premiumeconomy", "bkash", "travelportsoap", 52, 56, 239},
                {"multicity", "4", "economy/premiumeconomy", "sebl", "sabre", 53, 57, 240},
                {"multicity", "1", "first/business", "visa", "travelportsoap", 54, 58, 241},
                {"multicity", "4", "first/business", "master", "sabre", 55, 59, 242},
                {"multicity", "1", "business", "bkash", "travelportsoap", 56, 60, 243},
                {"multicity", "4", "business", "sebl", "sabre", 57, 61, 244},
                {"multicity", "1", "first", "visa", "travelportsoap", 58, 62, 245},
                {"multicity", "4", "first", "master", "sabre", 59, 63, 246}
        };
    }

    @DataProvider(name = "flight_domestic_emi")
    public Object[][] createData2() {
        return new Object[][]{
                {"oneway", "1", "economy", "ebl", "usbangla", 30, 0, 301},
                {"roundtrip", "4", "economy", "sebl", "travelportsoap", 31, 34, 302},
                {"oneway", "1", "economy", "ebl", "sabre", 32, 0, 303},
                {"roundtrip", "4", "economy", "brac", "novoair", 33, 36, 304},
                {"oneway", "1", "economy", "sebl", "airastra", 34, 0, 305},
                {"roundtrip", "4", "economy/premiumeconomy", "ebl", "usbangla", 35, 38, 306},
                {"oneway", "1", "economy/premiumeconomy", "brac", "travelportsoap", 36, 0, 307},
                {"roundtrip", "4", "economy/premiumeconomy", "ebl", "sabre", 37, 40, 308},
                {"oneway", "1", "economy/premiumeconomy", "brac", "novoair", 38, 0, 309},
                {"roundtrip", "4", "economy/premiumeconomy", "sebl", "airastra", 39, 42, 310}
        };
    }

    @DataProvider(name = "flight_international_emi")
    public Object[][] createData3() {
        return new Object[][]{
                {"oneway", "1", "economy", "ebl", "sabre", 30, 0, 401},
                {"roundtrip", "1", "economy", "brac", "travelportsoap", 31, 33, 402},
                {"oneway", "4", "economy", "sebl", "sabre", 32, 0, 403},
                {"roundtrip", "1", "economy", "ebl", "indigo", 33, 35, 404},
                {"oneway", "4", "economy", "brac", "jazeera", 34, 0, 405},
                {"roundtrip", "1", "economy", "sebl", "b2bsupplier", 35, 37, 406},
                {"oneway", "4", "economy/premiumeconomy", "ebl", "usbangla", 36, 0, 407},
                {"roundtrip", "1", "economy/premiumeconomy", "brac", "travelportsoap", 37, 39, 408},
                {"oneway", "4", "economy/premiumeconomy", "sebl", "sabre", 38, 0, 409},
                {"roundtrip", "1", "economy/premiumeconomy", "ebl", "indigo", 39, 41, 410},
                {"oneway", "4", "economy/premiumeconomy", "brac", "jazeera", 40, 0, 411},
                {"roundtrip", "1", "economy/premiumeconomy", "sebl", "b2bsupplier", 41, 43, 412},
                {"oneway", "4", "premiumeconomy", "ebl", "usbangla", 42, 0, 413},
                {"roundtrip", "1", "premiumeconomy", "brac", "travelportsoap", 43, 45, 414},
                {"oneway", "4", "premiumeconomy", "sebl", "sabre", 44, 0, 415},
                {"roundtrip", "1", "premiumeconomy", "ebl", "indigo", 45, 47, 416},
                {"oneway", "4", "premiumeconomy", "brac", "jazeera", 46, 0, 417},
                {"roundtrip", "1", "premiumeconomy", "sebl", "b2bsupplier", 47, 49, 418},
                {"oneway", "4", "first/business", "ebl", "usbangla", 48, 0, 419},
                {"roundtrip", "1", "first/business", "brac", "travelportsoap", 49, 51, 420},
                {"oneway", "4", "first/business", "sebl", "sabre", 50, 0, 421},
                {"roundtrip", "1", "first/business", "ebl", "indigo", 51, 53, 422},
                {"oneway", "4", "first/business", "brac", "jazeera", 52, 0, 423},
                {"roundtrip", "1", "first/business", "sebl", "b2bsupplier", 53, 55, 424},
                {"oneway", "4", "business", "ebl", "usbangla", 54, 0, 425},
                {"roundtrip", "1", "business", "brac", "travelportsoap", 55, 57, 426},
                {"oneway", "4", "business", "sebl", "sabre", 56, 0, 427},
                {"roundtrip", "1", "business", "ebl", "indigo", 57, 59, 428},
                {"oneway", "4", "business", "brac", "jazeera", 58, 0, 429},
                {"roundtrip", "1", "business", "sebl", "b2bsupplier", 59, 61, 430},
                {"oneway", "4", "first", "ebl", "usbangla", 60, 0, 431},
                {"roundtrip", "1", "first", "brac", "travelportsoap", 61, 63, 432},
                {"oneway", "4", "first", "sebl", "sabre", 62, 0, 433},
                {"roundtrip", "1", "first", "ebl", "indigo", 63, 65, 434},
                {"oneway", "4", "first", "brac", "jazeera", 64, 0, 435},
                {"roundtrip", "1", "first", "sebl", "b2bsupplier", 65, 67, 436},
                {"multicity", "1", "economy", "ebl", "travelportsoap", 50, 54, 437},
                {"multicity", "4", "economy", "brac", "sabre", 51, 55, 438},
                {"multicity", "1", "economy/premiumeconomy", "sebl", "travelportsoap", 52, 56, 439},
                {"multicity", "4", "economy/premiumeconomy", "ebl", "sabre", 53, 57, 440},
                {"multicity", "1", "first/business", "brac", "travelportsoap", 54, 58, 441},
                {"multicity", "4", "first/business", "sebl", "sabre", 55, 59, 442},
                {"multicity", "1", "business", "ebl", "travelportsoap", 56, 60, 443},
                {"multicity", "4", "business", "brac", "sabre", 57, 61, 444},
                {"multicity", "1", "first", "sebl", "travelportsoap", 58, 62, 445},
                {"multicity", "4", "first", "brac", "sabre", 59, 63, 446}
        };
    }

}
