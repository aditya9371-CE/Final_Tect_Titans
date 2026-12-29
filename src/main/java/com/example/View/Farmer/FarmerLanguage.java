package com.example.View.Farmer;

import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Labeled;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputControl;
import javafx.scene.chart.Axis;
import javafx.scene.chart.Chart;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.Collections;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class FarmerLanguage {
    enum Language {
        ENGLISH("English"),
        MARATHI("मराठी"),
        HINDI("हिंदी");

        private final String displayName;

        Language(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private static final String PREFERENCE_KEY = "farmer.language";
    private static final Preferences PREFERENCES = Preferences.userNodeForPackage(FarmerLanguage.class);
    private static final Map<Node, String> LABEL_TEXT = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Node, String> PROMPT_TEXT = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Parent, Boolean> OBSERVED_PARENTS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ComboBox<?>, Boolean> OBSERVED_COMBO_BOXES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Chart, String> CHART_TITLES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Axis<?>, String> AXIS_LABELS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Tooltip, String> TOOLTIP_TEXT = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MenuItem, String> MENU_TEXT = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Stage, String> STAGE_TITLES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, String> MARATHI = translations(
            "Farmer Profile", "शेतकरी प्रोफाइल", "Profile", "प्रोफाइल", "Dashboard", "डॅशबोर्ड",
            "Milk Guide", "दूध मार्गदर्शक", "Milk Production", "दूध उत्पादन", "My Product", "माझी उत्पादने",
            "Add product", "उत्पादन जोडा", "My order", "माझ्या ऑर्डर्स", "Earning", "कमाई",
            "About Us", "आमच्याबद्दल", "Logout", "बाहेर पडा", "MAIN MENU", "मुख्य मेनू",
            "Farmer Portal", "शेतकरी पोर्टल", "Personal Information", "वैयक्तिक माहिती",
            "Full Name", "पूर्ण नाव", "Email Address", "ईमेल पत्ता", "Mobile Number", "मोबाईल क्रमांक",
            "Dairy Farm Name", "दुग्धशाळेचे नाव", "Farm / Village Address", "शेत / गावाचा पत्ता",
            "Role", "भूमिका", "Select Language", "भाषा निवडा", "Language", "भाषा",
            "Choose a language", "भाषा निवडा", "Save Profile", "प्रोफाइल जतन करा",
            "Reset", "रीसेट", "Refresh", "रीफ्रेश", "Upload Photo", "फोटो अपलोड करा",
            "Active Farmer Session", "शेतकरी सत्र सक्रिय आहे", "Ready", "तयार",
            "Farmer", "शेतकरी", "FARMER", "शेतकरी", "Loading", "लोड होत आहे",
            "Add New Product", "नवीन उत्पादन जोडा", "Product Information", "उत्पादनाची माहिती",
            "My Products", "माझी उत्पादने", "My Orders", "माझ्या ऑर्डर्स",
            "Earnings & Finance", "कमाई आणि वित्त", "Product Manufacturing", "उत्पादन निर्मिती",
            "Milk Product Videos", "दुग्धजन्य उत्पादनांचे व्हिडिओ", "About Us", "आमच्याबद्दल",
            "Search", "शोधा", "Cancel", "रद्द करा", "Save", "जतन करा", "Delete", "हटवा",
            "Edit", "संपादित करा", "Add", "जोडा", "Submit", "सबमिट करा", "Send", "पाठवा",
            "Refresh", "रीफ्रेश", "Sync", "सिंक करा", "Upload", "अपलोड करा",
            "Select product", "उत्पादन निवडा", "Select product category", "उत्पादनाचा प्रकार निवडा",
            "Farmer / farm name", "शेतकरी / शेताचे नाव", "Enter full name", "पूर्ण नाव टाका",
            "Farmer email", "शेतकऱ्याचा ईमेल", "Enter mobile number", "मोबाईल क्रमांक टाका",
            "Enter dairy farm name", "दुग्धशाळेचे नाव टाका", "Enter village / farm address", "गाव / शेताचा पत्ता टाका",
            "No products added yet.", "अद्याप कोणतीही उत्पादने जोडलेली नाहीत.",
            "No customer orders synced yet.", "ग्राहकांच्या ऑर्डर्स अद्याप सिंक झालेल्या नाहीत.",
            "No Customer Orders Yet", "अद्याप ग्राहकांच्या ऑर्डर्स नाहीत",
            "Smart Business Insight", "व्यवसायासाठी महत्त्वाची माहिती",
            "TODAY", "आज", "ORDER ID", "ऑर्डर क्रमांक", "Order Date", "ऑर्डरची तारीख",
            "Accept Order", "ऑर्डर स्वीकारा", "Reject Order", "ऑर्डर नाकारा",
            "Mark Ready", "तयार म्हणून चिन्हांकित करा", "Mark Delivered", "वितरित म्हणून चिन्हांकित करा",
            "View Order Details", "ऑर्डरचा तपशील पहा", "Watch on YouTube", "YouTube वर पहा",
            "Upload Report", "अहवाल अपलोड करा", "Reset Defaults", "डीफॉल्ट रीसेट करा",
            "Revenue", "महसूल", "Expenses", "खर्च", "Profit", "नफा", "Orders", "ऑर्डर्स",
            "Price", "किंमत", "Stock", "साठा", "Quantity", "प्रमाण", "Description", "वर्णन",
            "Name", "नाव", "Email", "ईमेल", "Phone", "फोन", "Address", "पत्ता",
            "Product", "उत्पादन", "Products", "उत्पादने", "Customer", "ग्राहक",
            "Payment", "पेमेंट", "Status", "स्थिती", "Date", "तारीख", "Time", "वेळ",
            "Morning", "सकाळ", "Good", "शुभ", "Please", "कृपया", "Enter", "टाका",
            "Select", "निवडा", "Choose", "निवडा", "Available", "उपलब्ध", "Total", "एकूण",
            "Loading", "लोड होत आहे", "Saving", "जतन होत आहे", "Error", "त्रुटी",
            "Success", "यशस्वी", "Failed", "अयशस्वी", "Photo", "फोटो", "Image", "प्रतिमा",
            "Farm", "शेत", "Village", "गाव", "Milk", "दूध", "Fresh", "ताजे",
            "Customer", "ग्राहक", "Order", "ऑर्डर", "Earnings", "कमाई", "Finance", "वित्त",
            "Personal", "वैयक्तिक", "Information", "माहिती", "Category", "प्रकार",
            "Add Product", "उत्पादन जोडा", "No", "नाही", "Yet", "अद्याप", "Your", "तुमचे",
            "from", "पासून", "for", "साठी", "and", "आणि", "the", "हे", "to", "ला"
    );
    private static final Map<String, String> HINDI = translations(
            "Farmer Profile", "किसान प्रोफ़ाइल", "Profile", "प्रोफ़ाइल", "Dashboard", "डैशबोर्ड",
            "Milk Guide", "दूध मार्गदर्शिका", "Milk Production", "दूध उत्पादन", "My Product", "मेरे उत्पाद",
            "Add product", "उत्पाद जोड़ें", "My order", "मेरे ऑर्डर", "Earning", "कमाई",
            "About Us", "हमारे बारे में", "Logout", "लॉग आउट", "MAIN MENU", "मुख्य मेनू",
            "Farmer Portal", "किसान पोर्टल", "Personal Information", "व्यक्तिगत जानकारी",
            "Full Name", "पूरा नाम", "Email Address", "ईमेल पता", "Mobile Number", "मोबाइल नंबर",
            "Dairy Farm Name", "डेयरी फार्म का नाम", "Farm / Village Address", "खेत / गांव का पता",
            "Role", "भूमिका", "Select Language", "भाषा चुनें", "Language", "भाषा",
            "Choose a language", "भाषा चुनें", "Save Profile", "प्रोफ़ाइल सहेजें",
            "Reset", "रीसेट", "Refresh", "रीफ़्रेश", "Upload Photo", "फ़ोटो अपलोड करें",
            "Active Farmer Session", "किसान सत्र सक्रिय है", "Ready", "तैयार",
            "Farmer", "किसान", "FARMER", "किसान", "Loading", "लोड हो रहा है",
            "Add New Product", "नया उत्पाद जोड़ें", "Product Information", "उत्पाद की जानकारी",
            "My Products", "मेरे उत्पाद", "My Orders", "मेरे ऑर्डर",
            "Earnings & Finance", "कमाई और वित्त", "Product Manufacturing", "उत्पाद निर्माण",
            "Milk Product Videos", "डेयरी उत्पाद वीडियो", "Search", "खोजें", "Cancel", "रद्द करें",
            "Save", "सहेजें", "Delete", "हटाएं", "Edit", "संपादित करें", "Add", "जोड़ें",
            "Submit", "जमा करें", "Send", "भेजें", "Sync", "सिंक करें", "Upload", "अपलोड करें",
            "Select product", "उत्पाद चुनें", "Select product category", "उत्पाद श्रेणी चुनें",
            "Farmer / farm name", "किसान / खेत का नाम", "Enter full name", "पूरा नाम दर्ज करें",
            "Farmer email", "किसान का ईमेल", "Enter mobile number", "मोबाइल नंबर दर्ज करें",
            "Enter dairy farm name", "डेयरी फार्म का नाम दर्ज करें", "Enter village / farm address", "गांव / खेत का पता दर्ज करें",
            "No products added yet.", "अभी तक कोई उत्पाद नहीं जोड़ा गया है।",
            "No customer orders synced yet.", "ग्राहक के ऑर्डर अभी तक सिंक नहीं हुए हैं।",
            "No Customer Orders Yet", "अभी तक कोई ग्राहक ऑर्डर नहीं",
            "Smart Business Insight", "व्यवसाय की महत्वपूर्ण जानकारी", "TODAY", "आज",
            "ORDER ID", "ऑर्डर आईडी", "Order Date", "ऑर्डर की तारीख",
            "Accept Order", "ऑर्डर स्वीकार करें", "Reject Order", "ऑर्डर अस्वीकार करें",
            "Mark Ready", "तैयार के रूप में चिह्नित करें", "Mark Delivered", "डिलीवर के रूप में चिह्नित करें",
            "View Order Details", "ऑर्डर का विवरण देखें", "Watch on YouTube", "YouTube पर देखें",
            "Upload Report", "रिपोर्ट अपलोड करें", "Reset Defaults", "डिफ़ॉल्ट रीसेट करें",
            "Revenue", "राजस्व", "Expenses", "खर्च", "Profit", "लाभ", "Orders", "ऑर्डर",
            "Price", "कीमत", "Stock", "स्टॉक", "Quantity", "मात्रा", "Description", "विवरण",
            "Name", "नाम", "Email", "ईमेल", "Phone", "फ़ोन", "Address", "पता",
            "Product", "उत्पाद", "Products", "उत्पाद", "Customer", "ग्राहक",
            "Payment", "भुगतान", "Status", "स्थिति", "Date", "तारीख", "Time", "समय",
            "Morning", "सुबह", "Good", "शुभ", "Please", "कृपया", "Enter", "दर्ज करें",
            "Select", "चुनें", "Choose", "चुनें", "Available", "उपलब्ध", "Total", "कुल",
            "Saving", "सहेजा जा रहा है", "Error", "त्रुटि", "Success", "सफल",
            "Failed", "विफल", "Photo", "फ़ोटो", "Image", "छवि", "Farm", "खेत",
            "Village", "गांव", "Milk", "दूध", "Fresh", "ताज़ा", "Earnings", "कमाई",
            "Finance", "वित्त", "Personal", "व्यक्तिगत", "Information", "जानकारी",
            "Category", "श्रेणी", "Add Product", "उत्पाद जोड़ें", "No", "नहीं",
            "Yet", "अभी तक", "Your", "आपका", "from", "से", "for", "के लिए",
            "and", "और", "the", "यह", "to", "को"
    );
    static {
        MARATHI.putAll(translations(
                "MY DAIRY FARM", "माझी डेअरी", "FARMER PORTAL", "शेतकरी पोर्टल",
                "PRODUCT CATALOG", "उत्पादन सूची", "INVENTORY CATALOG", "साठा सूची",
                "ORDER MANAGEMENT", "ऑर्डर व्यवस्थापन", "VIDEO GUIDE", "व्हिडिओ मार्गदर्शक",
                "FARMER DASHBOARD", "शेतकरी डॅशबोर्ड", "Earnings Dashboard", "कमाई डॅशबोर्ड",
                "A dairy farm management application for keeping products, orders, production, and earnings together.", "उत्पादने, ऑर्डर्स, उत्पादन आणि कमाई एकाच ठिकाणी व्यवस्थापित करण्यासाठी डेअरी फार्म व्यवस्थापन अनुप्रयोग.",
                "Mentors & Instructors", "मार्गदर्शक आणि प्रशिक्षक",
                "People who have supported our technical learning and project work.", "आमच्या तांत्रिक शिक्षणात आणि प्रकल्पाच्या कामात मदत करणारे.",
                "His guidance, encouragement, and practical insights helped us improve our programming knowledge and problem-solving skills.", "त्यांच्या मार्गदर्शनाने, प्रोत्साहनाने आणि व्यावहारिक सूचनांनी आमचे प्रोग्रामिंग ज्ञान आणि समस्या सोडवण्याची कौशल्ये सुधारली.",
                "His teaching and continued support helped us understand programming concepts and apply technical skills to real-world projects.", "त्यांच्या शिकवणीने आणि सातत्यपूर्ण मदतीने आम्हाला प्रोग्रामिंग संकल्पना समजून प्रत्यक्ष प्रकल्पांत तांत्रिक कौशल्ये वापरता आली.",
                "A technology training institute focused on technical knowledge and practical programming skills.", "तांत्रिक ज्ञान आणि व्यावहारिक प्रोग्रामिंग कौशल्यांवर लक्ष केंद्रित करणारी तंत्रज्ञान प्रशिक्षण संस्था.",
                "Project Team", "प्रकल्प पथक", "Meet the team members behind My Dairy Farm.", "माझी डेअरीमागील पथकातील सदस्यांना भेटा.",
                "Application Information", "अनुप्रयोगाची माहिती",
                "My Dairy Farm is a dairy farm management application designed to simplify and digitize everyday dairy business operations.", "माझी डेअरी हा दैनंदिन डेअरी व्यवसायाचे काम सोपे आणि डिजिटल करण्यासाठी तयार केलेला डेअरी फार्म व्यवस्थापन अनुप्रयोग आहे.",
                "Product Management: Manage dairy products, prices, and stock.", "उत्पादन व्यवस्थापन: डेअरी उत्पादने, किंमती आणि साठा व्यवस्थापित करा.",
                "Order Management: Track and manage farmer orders.", "ऑर्डर व्यवस्थापन: शेतकऱ्यांच्या ऑर्डर्सचा मागोवा घ्या आणि व्यवस्थापित करा.",
                "Production Management: Maintain manufacturing and production records.", "उत्पादन व्यवस्थापन: निर्मिती आणि उत्पादनाच्या नोंदी ठेवा.",
                "Earnings Management: Monitor income and payment details.", "कमाई व्यवस्थापन: उत्पन्न आणि पेमेंटचा तपशील पाहा.",
                "Stock Management: Keep track of product availability.", "साठा व्यवस्थापन: उत्पादनांची उपलब्धता तपासा.",
                "Our Mission", "आमचे ध्येय",
                "To make dairy farm management easier, faster, and more organized through technology. We aim to reduce manual work, improve operational efficiency, and provide farmers with a simple digital platform.", "तंत्रज्ञानाच्या मदतीने डेअरी फार्म व्यवस्थापन सोपे, जलद आणि अधिक सुव्यवस्थित करणे. हाताने करावे लागणारे काम कमी करणे, कार्यक्षमता वाढवणे आणि शेतकऱ्यांना सोपे डिजिटल व्यासपीठ देणे हे आमचे ध्येय आहे.",
                "Our Vision", "आमची दृष्टी",
                "To contribute to the digital transformation of the dairy industry with smart, reliable, and user-friendly solutions that help farmers manage their businesses efficiently.", "शेतकऱ्यांना व्यवसाय कार्यक्षमतेने व्यवस्थापित करण्यास मदत करणारी स्मार्ट, विश्वासार्ह आणि वापरण्यास सोपी साधने देऊन डेअरी उद्योगाच्या डिजिटल परिवर्तनात योगदान देणे.",
                "Industry-oriented technical training", "उद्योगाभिमुख तांत्रिक प्रशिक्षण",
                "Hands-on programming and practical learning", "प्रत्यक्ष प्रोग्रामिंग आणि व्यावहारिक शिक्षण",
                "Software development and problem-solving", "सॉफ्टवेअर विकास आणि समस्या निराकरण",
                "Real-world project development", "वास्तविक प्रकल्पांचा विकास",
                "Career-oriented technical skill development", "करिअर-केंद्रित तांत्रिक कौशल्य विकास",
                "Project Team Member", "प्रकल्प पथक सदस्य", "Institute", "संस्था", "Mentor", "मार्गदर्शक",
                "Instructor", "प्रशिक्षक", "About Us", "आमच्याबद्दल",
                "Add your fresh organic dairy products for customers to discover and order.", "ग्राहकांना पाहण्यासाठी आणि ऑर्डर करण्यासाठी ताजी सेंद्रिय डेअरी उत्पादने जोडा.",
                "Fill in accurate pricing, stock, and product imagery.", "योग्य किंमत, साठा आणि उत्पादनाचे छायाचित्र भरा.",
                "FRESH DAIRY", "ताजे दुग्धजन्य पदार्थ", "QUALITY FIRST", "गुणवत्तेला प्राधान्य",
                "REQUIRED FIELDS", "आवश्यक माहिती", "Product Name", "उत्पादनाचे नाव",
                "Category", "प्रकार", "Price", "किंमत", "Available Quantity", "उपलब्ध प्रमाण",
                "Upload Product Image", "उत्पादनाचा फोटो अपलोड करा", "Choose Image", "फोटो निवडा",
                "Image Files", "प्रतिमा फाइल्स", "Image Error", "प्रतिमेची त्रुटी",
                "This image could not be opened.", "ही प्रतिमा उघडता आली नाही.",
                "Could not load the selected image.", "निवडलेली प्रतिमा लोड करता आली नाही.",
                "Missing Information", "माहिती अपूर्ण आहे", "Please fill in all required fields.", "कृपया सर्व आवश्यक माहिती भरा.",
                "Invalid Number", "अवैध संख्या", "Price and quantity must be positive numbers.", "किंमत आणि प्रमाण शून्यापेक्षा जास्त असणे आवश्यक आहे.",
                "Cloudinary upload failed.", "Cloudinary वर अपलोड अयशस्वी झाले.",
                "We couldn't save your product to the catalog. Please check your connection and try again.", "उत्पादन सूचीमध्ये उत्पादन जतन करता आले नाही. कृपया इंटरनेट तपासून पुन्हा प्रयत्न करा.",
                "Product Added", "उत्पादन जोडले", "has been added to your product catalog successfully.", "उत्पादन सूचीमध्ये यशस्वीरित्या जोडले.",
                "Could not save product.", "उत्पादन जतन करता आले नाही.",
                "e.g. Fresh Cow Milk", "उदा. ताजे गाईचे दूध", "Per Litre", "प्रति लिटर",
                "Per Kg", "प्रति किलो", "Per 500 g", "प्रति ५०० ग्रॅम", "Per 250 g", "प्रति २५० ग्रॅम",
                "Per Piece", "प्रति नग", "Litre", "लिटर", "Gram", "ग्रॅम", "Pieces", "नग",
                "Product Description", "उत्पादनाचे वर्णन",
                "Enter product details, freshness, quality and storage information...", "उत्पादनाचा तपशील, ताजेपणा, गुणवत्ता आणि साठवणुकीची माहिती लिहा...",
                "Please double-check the price and available stock quantity before adding to catalog.", "उत्पादन सूचीमध्ये जोडण्यापूर्वी किंमत आणि उपलब्ध साठा पुन्हा तपासा.",
                "Track your sales, customer payments, and dairy business performance.", "तुमची विक्री, ग्राहकांचे पेमेंट आणि डेअरी व्यवसायाची कामगिरी पाहा.",
                "Financial Overview", "आर्थिक आढावा", "Totals use this farmer's paid orders and recorded manufacturing costs.", "एकूण आकडे या शेतकऱ्याच्या भरलेल्या ऑर्डर्स आणि नोंदवलेल्या उत्पादन खर्चावर आधारित आहेत.",
                "Last 7 Days", "मागील ७ दिवस", "Last 30 Days", "मागील ३० दिवस",
                "Last 6 Months", "मागील ६ महिने", "This Year", "हे वर्ष",
                "TOTAL REVENUE", "एकूण उत्पन्न", "Total value of paid orders", "भरलेल्या ऑर्डर्सचे एकूण मूल्य",
                "TOTAL EXPENSES", "एकूण खर्च", "Recorded manufacturing costs", "नोंदवलेला उत्पादन खर्च",
                "NET PROFIT", "निव्वळ नफा", "Revenue minus recorded costs", "उत्पन्नातून नोंदवलेला खर्च वजा",
                "ORDERS SOLD", "विकलेल्या ऑर्डर्स", "Paid orders in selected period", "निवडलेल्या कालावधीतील भरलेल्या ऑर्डर्स",
                "Period", "कालावधी", "Amount (₹)", "रक्कम (₹)", "Revenue vs Expenses", "उत्पन्न विरुद्ध खर्च",
                "Revenue Analytics", "उत्पन्न विश्लेषण", "Paid order totals and recorded manufacturing costs by period.", "कालावधीनुसार भरलेल्या ऑर्डर्सची बेरीज आणि नोंदवलेला उत्पादन खर्च.",
                "FINANCIAL TREND", "आर्थिक कल", "Recorded Production Costs", "नोंदवलेला उत्पादन खर्च",
                "Where Money Goes", "खर्चाचा तपशील", "Manufacturing costs grouped by product.", "उत्पादनानुसार उत्पादन खर्च.",
                "Profit (₹)", "नफा (₹)", "Net Profit by Period", "कालावधीनुसार निव्वळ नफा",
                "Revenue minus recorded manufacturing costs.", "उत्पन्नातून नोंदवलेला उत्पादन खर्च वजा.",
                "ACTUAL DATA", "प्रत्यक्ष माहिती", "Recent Transactions", "अलीकडील व्यवहार",
                "Earnings and manufacturing costs recorded for your farmer account", "तुमच्या शेतकरी खात्यात नोंदवलेली कमाई आणि उत्पादन खर्च",
                "LIVE + RECENT", "थेट आणि अलीकडील", "DESCRIPTION", "वर्णन",
                "DATE", "तारीख", "STATUS", "स्थिती", "AMOUNT", "रक्कम",
                "Revenue and expenses below are calculated from your Firestore earnings and manufacturing batch records.", "खालील उत्पन्न आणि खर्चाची गणना Firestore मधील कमाई आणि उत्पादन नोंदींवरून केली आहे.",
                "Farmer account identity is missing. Please sign in again.", "शेतकरी खात्याची ओळख उपलब्ध नाही. कृपया पुन्हा साइन इन करा.",
                "Could not load farmer financial data from Firestore.", "Firestore मधून शेतकऱ्याची आर्थिक माहिती लोड करता आली नाही.",
                "Customer Order", "ग्राहकाची ऑर्डर", "Paid order total", "भरलेल्या ऑर्डरची एकूण रक्कम",
                "Customer Orders", "ग्राहकांच्या ऑर्डर्स", "Recorded earnings", "नोंदवलेली कमाई",
                "Manufacturing production cost", "उत्पादन निर्मितीचा खर्च", "No earnings or manufacturing expenses recorded for this period.", "या कालावधीसाठी कमाई किंवा उत्पादन खर्चाची नोंद नाही.",
                "Received", "प्राप्त झाले", "Manage your fresh dairy products, live stock, and customer orders effortlessly.", "ताजी डेअरी उत्पादने, साठा आणि ग्राहकांच्या ऑर्डर्स सहजपणे व्यवस्थापित करा.",
                "Cached farm data", "साठवलेली शेताची माहिती", "Waiting for Firestore sync...", "Firestore सिंकची प्रतीक्षा...",
                "Total Products", "एकूण उत्पादने", "Active Dairy Catalog", "सक्रिय डेअरी सूची",
                "Total Stock", "एकूण साठा", "Fresh Available Units", "उपलब्ध ताजे नग",
                "Total Orders", "एकूण ऑर्डर्स", "Live Customer Orders", "चालू ग्राहक ऑर्डर्स",
                "Total Earnings", "एकूण कमाई", "Total Farm Revenue", "शेताचे एकूण उत्पन्न",
                "Recent Activity", "अलीकडील हालचाली", "Live product & Firestore sync updates", "उत्पादन आणि Firestore सिंकची थेट माहिती",
                "Real-time incoming customer purchases", "ग्राहकांच्या येणाऱ्या खरेदीची थेट माहिती",
                "Incoming customer orders will appear here with colorful highlights.", "ग्राहकांच्या नवीन ऑर्डर्स येथे दिसतील.",
                "Your farm updates and live sync logs will appear here.", "तुमच्या शेताच्या अद्यतनांची आणि थेट सिंक नोंदी येथे दिसतील.",
                "Open Profile", "प्रोफाइल उघडा", "Upload Profile Photo", "प्रोफाइल फोटो अपलोड करा",
                "Remove Photo", "फोटो काढून टाका", "Choose Profile Photo", "प्रोफाइल फोटो निवडा",
                "Good Morning", "शुभ सकाळ", "You will exit the Farmer Dashboard.", "तुम्ही शेतकरी डॅशबोर्डमधून बाहेर पडाल.",
                "Are you sure you want to logout?", "तुम्हाला खात्रीने लॉग आउट करायचे आहे का?",
                "You are about to log out of your farmer account.", "तुम्ही तुमच्या शेतकरी खात्यातून लॉग आउट करत आहात.",
                "Orders placed for your farm, with live status and payment updates.", "तुमच्या शेतासाठी आलेल्या ऑर्डर्स, त्यांची सद्यस्थिती आणि पेमेंट अद्यतने.",
                "TOTAL ORDERS", "एकूण ऑर्डर्स", "NEW / PENDING", "नवीन / प्रलंबित",
                "PROCESSING", "प्रक्रियेत", "READY", "तयार", "DELIVERED", "वितरित",
                "Search Order ID, Customer Name, or Product...", "ऑर्डर क्रमांक, ग्राहकाचे नाव किंवा उत्पादन शोधा...",
                "All Orders", "सर्व ऑर्डर्स", "Pending", "प्रलंबित", "Processing", "प्रक्रियेत",
                "Cancelled", "रद्द", "Orders for Your Farm", "तुमच्या शेतासाठी आलेल्या ऑर्डर्स",
                "Accepting an order credits Farmer Earnings; Transport earnings are credited after delivery.", "ऑर्डर स्वीकारल्यावर शेतकऱ्याच्या कमाईत रक्कम जमा होते; वाहतूक कमाई वितरणानंतर जमा होते.",
                "Syncing orders & notifications from Firestore...", "Firestore मधून ऑर्डर्स आणि सूचना सिंक होत आहेत...",
                "orders &", "ऑर्डर्स आणि", "notifications.", "सूचना.",
                "Firestore sync failed:", "Firestore सिंक अयशस्वी:",
                "Farmer Notifications", "शेतकरी सूचना", "No notifications in Firestore yet.", "Firestore मध्ये अद्याप सूचना नाहीत.",
                "Farmer account identity is missing. Please sign in again.", "शेतकरी खात्याची ओळख उपलब्ध नाही. कृपया पुन्हा साइन इन करा.",
                "Could not load orders from Firestore.", "Firestore मधून ऑर्डर्स लोड करता आल्या नाहीत.",
                "Address not provided", "पत्ता दिलेला नाही", "Order update", "ऑर्डर अद्यतन",
                "Accepted", "स्वीकारले", "Farmer share", "शेतकऱ्याचा हिस्सा",
                "credited. Transport earnings are credited after delivery.", "जमा झाले. वाहतूक कमाई वितरणानंतर जमा होते.",
                "No orders found for this farmer.", "या शेतकऱ्यासाठी ऑर्डर्स आढळल्या नाहीत.",
                "ORDER ID", "ऑर्डर क्रमांक", "Order Date", "ऑर्डरची तारीख",
                "Farmer Share", "शेतकऱ्याचा हिस्सा", "Transport", "वाहतूक",
                "CUSTOMER", "ग्राहक", "PRODUCTS", "उत्पादने", "QUANTITY", "प्रमाण",
                "TOTAL AMOUNT", "एकूण रक्कम", "PAYMENT", "पेमेंट",
                "Customer Order Details", "ग्राहकाच्या ऑर्डरचा तपशील", "Customer Name", "ग्राहकाचे नाव",
                "Order ID", "ऑर्डर क्रमांक", "Products", "उत्पादने", "Quantity", "प्रमाण",
                "Total Amount", "एकूण रक्कम", "Farmer Share (100%)", "शेतकऱ्याचा हिस्सा (१००%)",
                "Transport 20% Fee", "वाहतूक शुल्क २०%", "Payment Status", "पेमेंटची स्थिती",
                "Order Status", "ऑर्डरची स्थिती", "Delivery Address", "वितरणाचा पत्ता",
                "Are you sure you want to reject this customer order?", "तुम्हाला खात्रीने ही ग्राहकाची ऑर्डर नाकारायची आहे का?",
                "Orders placed for your farm, with live status and payment updates.", "तुमच्या शेतासाठी आलेल्या ऑर्डर्स, त्यांची सद्यस्थिती आणि पेमेंट अद्यतने.",
                "Manage your fresh dairy products, prices, stock, and live customer orders.", "ताजी डेअरी उत्पादने, किंमती, साठा आणि ग्राहकांच्या चालू ऑर्डर्स व्यवस्थापित करा.",
                "Listed dairy products", "सूचीतील डेअरी उत्पादने", "Available Stock", "उपलब्ध साठा",
                "Total units across catalog", "सूचीतील एकूण नग", "Low Stock", "कमी साठा",
                "Items needing restock", "पुन्हा साठा भरण्याची गरज असलेली उत्पादने",
                "Customer Ordered & Paid Products (Firestore)", "ग्राहकांनी ऑर्डर केलेली आणि पेमेंट केलेली उत्पादने (Firestore)",
                "Products placed by customers from Cart & Payments.", "ग्राहकांनी कार्ट आणि पेमेंटमधून केलेल्या ऑर्डर्स.",
                "Fetching products & customer orders from Firestore...", "Firestore मधून उत्पादने आणि ग्राहकांच्या ऑर्डर्स मिळवत आहे...",
                "Synced", "सिंक झाले", "products &", "उत्पादने आणि", "ordered records.", "ऑर्डर नोंदी.",
                "Firestore unreachable — showing local added products.", "Firestore शी संपर्क होत नाही — स्थानिकरित्या जोडलेली उत्पादने दाखवत आहे.",
                "No customer orders synced yet.", "ग्राहकांच्या ऑर्डर्स अद्याप सिंक झालेल्या नाहीत.",
                "No products added yet. Click '＋ Add Product' to add one.", "अद्याप उत्पादने जोडलेली नाहीत. उत्पादन जोडण्यासाठी '＋ उत्पादन जोडा' निवडा.",
                "Stock:", "साठा:", "Edit Product", "उत्पादन संपादित करा", "Edit Product Details", "उत्पादनाचा तपशील संपादित करा",
                "Product name:", "उत्पादनाचे नाव:", "Delete Product", "उत्पादन हटवा",
                "New Dairy Product", "नवीन डेअरी उत्पादन", "Product name (e.g. Paneer, Ghee, Curd, Butter, Cheese, Shrikhand):", "उत्पादनाचे नाव (उदा. पनीर, तूप, दही, लोणी, चीज, श्रीखंड):",
                "Product Price", "उत्पादनाची किंमत", "Enter product price", "उत्पादनाची किंमत लिहा",
                "Price (e.g. 80):", "किंमत (उदा. ८०):", "Product Stock", "उत्पादनाचा साठा",
                "Enter available stock", "उपलब्ध साठा लिहा", "Stock (e.g. 20):", "साठा (उदा. २०):",
                "Choose Product Photo (Optional)", "उत्पादनाचा फोटो निवडा (पर्यायी)",
                "From fresh milk to quality dairy products — log every batch with full transparency.", "ताज्या दुधापासून दर्जेदार डेअरी उत्पादनांपर्यंत — प्रत्येक बॅचची संपूर्ण नोंद ठेवा.",
                "RAW MILK", "कच्चे दूध", "Milk Tracking", "दुधाचा मागोवा", "Record exact milk used per batch", "प्रत्येक बॅचमध्ये वापरलेल्या दुधाची अचूक नोंद करा",
                "PRODUCTION", "उत्पादन", "Batch Management", "बॅच व्यवस्थापन", "Track product quantities & yield", "उत्पादनाचे प्रमाण आणि मिळालेले उत्पादन नोंदवा",
                "TRANSPARENCY", "पारदर्शकता", "Quality Records", "गुणवत्तेच्या नोंदी", "Keep verified supporting evidence", "पडताळणीसाठी पुरावे जतन करा",
                "Create Manufacturing Batch", "उत्पादन बॅच तयार करा", "Enter the actual details of the dairy product you manufacture.", "तुम्ही तयार केलेल्या डेअरी उत्पादनाचा अचूक तपशील भरा.",
                "Fresh Milk", "ताजे दूध", "Unique Batch ID", "बॅचचा अद्वितीय क्रमांक",
                "Farm / Farmer Name", "शेत / शेतकऱ्याचे नाव", "Milk Used (Litres)", "वापरलेले दूध (लिटर)",
                "Quantity Produced (kg/L)", "तयार झालेले प्रमाण (किलो/लिटर)", "Production Cost (₹)", "उत्पादन खर्च (₹)",
                "Production Timeline", "उत्पादनाचा कालावधी", "Manufacturing Date", "निर्मितीची तारीख",
                "Expiry / Best Before Date", "समाप्ती / वापरण्याची अंतिम तारीख",
                "Ingredients & Process", "साहित्य आणि प्रक्रिया", "Traditional Method", "पारंपरिक पद्धत",
                "Machine-assisted Process", "यंत्राच्या मदतीने प्रक्रिया", "Select process type", "प्रक्रियेचा प्रकार निवडा",
                "Enter actual ingredients used...", "वापरलेल्या साहित्याची माहिती लिहा...",
                "Describe the actual manufacturing steps followed...", "अवलंबलेल्या निर्मितीच्या पायऱ्या लिहा...",
                "Process Type", "प्रक्रियेचा प्रकार", "Ingredients Used", "वापरलेले साहित्य",
                "Manufacturing Process Details", "निर्मिती प्रक्रियेचा तपशील",
                "Quality & Authenticity", "गुणवत्ता आणि सत्यता", "Not Tested", "चाचणी झालेली नाही",
                "Test Pending", "चाचणी प्रलंबित", "Passed", "उत्तीर्ण", "Failed", "अयशस्वी",
                "I have supporting evidence for this quality status", "या गुणवत्ता स्थितीसाठी माझ्याकडे पुरावा आहे",
                "Only select Passed when a real quality test supports that result.", "प्रत्यक्ष गुणवत्ता चाचणीतून सिद्ध झाल्यासच उत्तीर्ण निवडा.",
                "Quality Test Status", "गुणवत्ता चाचणीची स्थिती", "Verification", "पडताळणी",
                "Manufacturing Photos", "निर्मितीचे फोटो", "Upload Batch Photo", "बॅचचा फोटो अपलोड करा",
                "Save Manufacturing Batch", "उत्पादन बॅच जतन करा", "Clear Form", "फॉर्म रिकामा करा",
                "Recent Manufacturing Batches", "अलीकडील उत्पादन बॅच",
                "Synced live from Firestore (manufacturing_batches).", "Firestore मधून थेट सिंक झाले (manufacturing_batches).",
                "Loading batches from backend...", "बॅकएंडमधून बॅच लोड होत आहेत...",
                "Firestore could not load manufacturing batches.", "Firestore मधून उत्पादन बॅच लोड करता आल्या नाहीत.",
                "No batches found in Firestore yet.", "Firestore मध्ये अद्याप बॅच आढळल्या नाहीत.",
                "Could not load batches from Firestore.", "Firestore मधून बॅच लोड करता आल्या नाहीत.",
                "Choose Manufacturing Photo", "निर्मितीचा फोटो निवडा", "Please complete all required fields.", "कृपया सर्व आवश्यक माहिती भरा.",
                "Enter valid positive milk and quantity values. Cost cannot be negative.", "दुधाचे आणि प्रमाणाचे शून्यापेक्षा जास्त वैध आकडे भरा. खर्च ऋण असू शकत नाही.",
                "Expiry date cannot be earlier than manufacturing date.", "समाप्तीची तारीख निर्मितीच्या तारखेपूर्वीची असू शकत नाही.",
                "Confirm supporting evidence before selecting Passed.", "उत्तीर्ण निवडण्यापूर्वी पुराव्याची खात्री करा.",
                "A failed test cannot be marked as passed/verified.", "अयशस्वी चाचणीला उत्तीर्ण किंवा पडताळलेले म्हणून नोंदवता येत नाही.",
                "Not specified", "निर्दिष्ट नाही", "Uploading photo to Cloudinary...", "Cloudinary वर फोटो अपलोड होत आहे...",
                "Saving batch to Firestore...", "Firestore मध्ये बॅच जतन होत आहे...",
                "Saved to Firestore", "Firestore मध्ये जतन झाले", "Failed to save batch to Firestore.", "Firestore मध्ये बॅच जतन करता आली नाही.",
                "Manufacturing batch saved to Firestore.", "उत्पादन बॅच Firestore मध्ये जतन झाली.",
                "Farm:", "शेत:", "Milk used:", "वापरलेले दूध:", "Quantity produced:", "तयार झालेले प्रमाण:",
                "Manufacturing date:", "निर्मितीची तारीख:", "Select any product to watch its YouTube tutorial video.", "YouTube मार्गदर्शक व्हिडिओ पाहण्यासाठी उत्पादन निवडा.",
                "Default YouTube links restored.", "डीफॉल्ट YouTube लिंक्स पुन्हा सेट केल्या.",
                "Paste YouTube video link...", "YouTube व्हिडिओची लिंक पेस्ट करा...",
                "Watch on YouTube", "YouTube वर पहा", "Enter a valid YouTube URL (youtube.com or youtu.be).", "वैध YouTube URL लिहा (youtube.com किंवा youtu.be).",
                "Sign in with a farmer account before uploading a guide report.", "मार्गदर्शक अहवाल अपलोड करण्यापूर्वी शेतकरी खात्यात साइन इन करा.",
                "Uploading", "अपलोड होत आहे", "guide details to Firestore...", "मार्गदर्शकाचा तपशील Firestore मध्ये...",
                "report. Admin can now view it in Reports.", "अहवाल. आता प्रशासक तो अहवाल पाहू शकतो.",
                "Upload failed. Check Firestore access and try again.", "अपलोड अयशस्वी झाले. Firestore प्रवेश तपासून पुन्हा प्रयत्न करा.",
                "Enter a valid YouTube URL first.", "प्रथम वैध YouTube URL लिहा.",
                "Opening YouTube in browser...", "ब्राउझरमध्ये YouTube उघडत आहे...",
                "Dairy Assistant", "डेअरी सहाय्यक", "Ask Dairy Assistant", "डेअरी सहाय्यकाला विचारा",
                "Farm summary", "शेताचा सारांश", "How to make paneer?", "पनीर कसे बनवायचे?",
                "Type your question...", "तुमचा प्रश्न लिहा...", "Typing...", "उत्तर तयार होत आहे...",
                "Namaste! 🐄 I'm your dairy assistant. Ask me about your farm, milk products, or say \"open earnings\".", "नमस्कार! 🐄 मी तुमचा डेअरी सहाय्यक आहे. तुमच्या शेताबद्दल किंवा दुग्धजन्य उत्पादनांबद्दल विचारा.",
                "I couldn't get an answer (", "मला उत्तर मिळू शकले नाही (", "). Check your internet and API key, then try again.", "). इंटरनेट तपासून पुन्हा प्रयत्न करा.",
                "Opening Add product.", "उत्पादन जोडण्याचे पान उघडत आहे.", "Opening your orders.", "तुमच्या ऑर्डर्सचे पान उघडत आहे.",
                "Opening your earnings.", "तुमच्या कमाईचे पान उघडत आहे.", "Opening your products.", "तुमच्या उत्पादनांचे पान उघडत आहे.",
                "Opening Milk Production.", "दूध उत्पादनाचे पान उघडत आहे.", "Opening the Milk Guide, which has video links for this.", "व्हिडिओ लिंक्ससाठी दूध मार्गदर्शक उघडत आहे.",
                "Going to the Dashboard.", "डॅशबोर्ड उघडत आहे.",
                "Select Farmer Profile Photo", "शेतकरी प्रोफाइलचा फोटो निवडा",
                "Local / Default Photo", "स्थानिक / डीफॉल्ट फोटो", "Local Photo Active", "स्थानिक फोटो सक्रिय",
                "Uploading...", "अपलोड होत आहे...", "Photo uploaded to Cloudinary. Saving to Firestore...", "फोटो Cloudinary वर अपलोड झाला. Firestore मध्ये जतन होत आहे...",
                "Error uploading photo to Cloudinary.", "Cloudinary वर फोटो अपलोड करताना त्रुटी आली.",
                "Photo uploaded to Cloudinary; saving product...", "फोटो Cloudinary वर अपलोड झाला; उत्पादन जतन होत आहे...",
                "Cloudinary upload error; saving product locally/Firestore.", "Cloudinary अपलोड त्रुटी; उत्पादन स्थानिकरित्या किंवा Firestore मध्ये जतन होत आहे.",
                "Error uploading photo to Cloudinary.", "Cloudinary वर फोटो अपलोड करताना त्रुटी आली.",
                "Syncing profile from Firestore...", "Firestore मधून प्रोफाइल सिंक होत आहे...",
                "No signed-in user ID; showing session details.", "साइन इन केलेल्या वापरकर्त्याचा ID नाही; सत्राचा तपशील दाखवत आहे.",
                "Profile not found; showing active session details.", "प्रोफाइल आढळले नाही; सध्याच्या सत्राचा तपशील दाखवत आहे.",
                "Profile synced with Firestore.", "प्रोफाइल Firestore सोबत सिंक झाले.",
                "Could not sync profile:", "प्रोफाइल सिंक करता आले नाही:",
                "Please enter your full name.", "कृपया तुमचे पूर्ण नाव लिहा.",
                "No active farmer document ID found.", "सक्रिय शेतकरी दस्तऐवजाचा ID आढळला नाही.",
                "Saving profile to Firestore...", "प्रोफाइल Firestore मध्ये जतन होत आहे...",
                "Profile saved successfully.", "प्रोफाइल यशस्वीरित्या जतन झाले.",
                "Farmer profile and this farmer's product pickup addresses updated in Firestore.", "शेतकरी प्रोफाइल आणि या शेतकऱ्याचे उत्पादन घेण्याचे पत्ते Firestore मध्ये अद्यतनित झाले.",
                "Profile/product address sync failed (check Firestore rules or auth token).", "प्रोफाइल किंवा उत्पादनाचा पत्ता सिंक झाला नाही (Firestore नियम किंवा प्रमाणीकरण तपासा).",
                "The farmer profile or one or more product pickup addresses could not be updated in Firestore.", "शेतकरी प्रोफाइल किंवा उत्पादन घेण्याचे एक किंवा अधिक पत्ते Firestore मध्ये अद्यतनित करता आले नाहीत.",
                "Error saving profile to Firestore.", "Firestore मध्ये प्रोफाइल जतन करताना त्रुटी आली.",
                "Local Photo Active", "स्थानिक फोटो सक्रिय", "Cloudinary Live", "Cloudinary सक्रिय",
                "Farmer Profile", "शेतकरी प्रोफाइल", "Refresh", "रीफ्रेश",
                "Sync Earnings", "कमाई सिंक करा", "Sync Batches", "बॅच सिंक करा",
                "Select Product Image", "उत्पादनाची प्रतिमा निवडा", "Choose Product Photo (Optional)", "उत्पादनाचा फोटो निवडा (पर्यायी)",
                "Choose Manufacturing Photo", "निर्मितीचा फोटो निवडा", "Select Language", "भाषा निवडा",
                "Logout", "लॉग आउट", "Cancel", "रद्द करा", "Save", "जतन करा",
                "Delete", "हटवा", "Edit", "संपादित करा", "Add", "जोडा",
                "OK", "ठीक आहे", "Yes", "होय", "No", "नाही", "Close", "बंद करा",
                "Revenue", "उत्पन्न", "Expenses", "खर्च", "Net Profit", "निव्वळ नफा",
                "Products", "उत्पादने", "Customer", "ग्राहक", "Order", "ऑर्डर",
                "Loading", "लोड होत आहे", "Saving", "जतन होत आहे", "Select", "निवडा",
                "Choose", "निवडा", "Available", "उपलब्ध", "Total", "एकूण", "Stock", "साठा",
                "Farm", "शेत", "Milk", "दूध", "Fresh", "ताजे", "Photo", "फोटो",
                "Image", "प्रतिमा", "Error", "त्रुटी", "Success", "यशस्वी",
                "Failed", "अयशस्वी", "Date", "तारीख", "Status", "स्थिती", "Time", "वेळ",
                "New", "नवीन", "Ready", "तयार", "Delivered", "वितरित", "Cancelled", "रद्द",
                "Order", "ऑर्डर", "Description", "वर्णन", "Category", "प्रकार",
                "Price", "किंमत", "Quantity", "प्रमाण", "Information", "माहिती",
                "Production", "उत्पादन", "Batch", "बॅच", "Quality", "गुणवत्ता",
                "Upload", "अपलोड", "Search", "शोधा", "Payment", "पेमेंट",
                "Milk", "दूध", "Paneer", "पनीर", "Ghee", "तूप", "Curd", "दही",
                "Butter", "लोणी", "Cheese", "चीज", "Buttermilk", "ताक",
                "Other", "इतर", "Per Litre", "प्रति लिटर", "Per Kg", "प्रति किलो",
                "Per 500 g", "प्रति ५०० ग्रॅम", "Per 250 g", "प्रति २५० ग्रॅम", "Per Piece", "प्रति नग",
                "Litre", "लिटर", "Gram", "ग्रॅम", "Pieces", "नग",
                "Last 7 Days", "मागील ७ दिवस", "Last 30 Days", "मागील ३० दिवस",
                "Last 6 Months", "मागील ६ महिने", "This Year", "हे वर्ष",
                "All Orders", "सर्व ऑर्डर्स", "Pending", "प्रलंबित", "Processing", "प्रक्रियेत",
                "Ready", "तयार", "Delivered", "वितरित", "Cancelled", "रद्द",
                "Not Tested", "चाचणी झालेली नाही", "Test Pending", "चाचणी प्रलंबित",
                "Traditional Method", "पारंपरिक पद्धत", "Machine-assisted Process", "यंत्राच्या मदतीने प्रक्रिया",
                "My Dairy Farm — Farmer Dashboard", "माझी डेअरी — शेतकरी डॅशबोर्ड",
                "Choose Profile Photo", "प्रोफाइल फोटो निवडा",
                "●  Live Synced at", "●  येथे थेट सिंक झाले",
                "●  Offline Mode", "●  ऑफलाइन मोड", "●  Syncing live farm data...", "●  शेताची माहिती थेट सिंक होत आहे...",
                "●  Syncing orders & notifications from Firestore...", "●  Firestore मधून ऑर्डर्स आणि सूचना सिंक होत आहेत...",
                "●  Syncing earnings from Firestore...", "●  Firestore मधून कमाई सिंक होत आहे...",
                "●  Loading orders from Firestore...", "●  Firestore मधून ऑर्डर्स लोड होत आहेत...",
                "●  Loading farmer products...", "●  शेतकऱ्याची उत्पादने लोड होत आहेत...",
                "●  Fetching products & customer orders from Firestore...", "●  Firestore मधून उत्पादने आणि ग्राहकांच्या ऑर्डर्स मिळवत आहे...",
                "●  Uploading photo to Cloudinary...", "●  Cloudinary वर फोटो अपलोड होत आहे...",
                "●  Photo uploaded to Cloudinary. Saving to Firestore...", "●  फोटो Cloudinary वर अपलोड झाला. Firestore मध्ये जतन होत आहे...",
                "●  Photo uploaded to Cloudinary; saving product...", "●  फोटो Cloudinary वर अपलोड झाला; उत्पादन जतन होत आहे...",
                "●  Uploading product photo to Cloudinary...", "●  उत्पादनाचा फोटो Cloudinary वर अपलोड होत आहे...",
                "●  Uploading photo to Cloudinary...", "●  Cloudinary वर फोटो अपलोड होत आहे...",
                "●  Firestore sync failed:", "●  Firestore सिंक अयशस्वी:",
                "●  Could not load financial data:", "●  आर्थिक माहिती लोड करता आली नाही:",
                "●  Profile/product address sync failed", "●  प्रोफाइल किंवा उत्पादनाचा पत्ता सिंक झाला नाही",
                "●  Error saving profile.", "●  प्रोफाइल जतन करताना त्रुटी आली.",
                "Dairy", "डेअरी", "Fresh farm product", "शेतातील ताजे उत्पादन",
                "Order", "ऑर्डर", "Processing", "प्रक्रियेत", "Accepted", "स्वीकारले",
                "Confirmed", "पुष्टी झाली", "WAITING_TRANSPORT", "वाहतुकीची प्रतीक्षा",
                "No photo selected", "फोटो निवडलेला नाही", "Synced with Firestore", "Firestore सोबत सिंक झाले",
                "Choose", "निवडा", "No", "नाही", "Yes", "होय", "Close", "बंद करा",
                "Expiry", "समाप्ती", "Process", "प्रक्रिया", "Ingredients", "साहित्य",
                "produced", "तयार झालेले", "used", "वापरलेले", "cost", "खर्च",
                "Images", "प्रतिमा", "PAYMENT", "पेमेंट",
                "PAID", "भरले", "SUCCESS", "यशस्वी", "RECEIVED", "प्राप्त",
                "COMPLETED", "पूर्ण", "PROCESSING", "प्रक्रियेत", "READY", "तयार",
                "DELIVERED", "वितरित", "CANCELLED", "रद्द", "REJECTED", "नाकारणे",
                "PENDING", "प्रलंबित", "CONFIRMED", "पुष्टी झाली",
                "ACCEPTED", "स्वीकारले", "WAITING_FOR_TRANSPORT", "वाहतुकीची प्रतीक्षा",
                "WAITING_TRANSPORT", "वाहतुकीची प्रतीक्षा", "PENDING_FARMER_APPROVAL", "शेतकऱ्याच्या मंजुरीची प्रतीक्षा",
                "WAITING_FARMER_APPROVAL", "शेतकऱ्याच्या मंजुरीची प्रतीक्षा", "READY_FOR_PICKUP", "उचलण्यासाठी तयार",
                "ORDER_CONFIRMED", "ऑर्डरची पुष्टी झाली", "ORDER_READY_FOR_FARMER", "शेतकऱ्यासाठी ऑर्डर तयार",
                "PENDING_TRANSPORT", "वाहतुकीची प्रतीक्षा", "PENDING_PAYMENT", "पेमेंट प्रलंबित", "PENDING_PA", "पेमेंट प्रलंबित",
                "Uploaded", "अपलोड झाले", "Uploading", "अपलोड होत आहे",
                "unknown", "अज्ञात", "Local", "स्थानिक", "Cached", "साठवलेले",
                "data", "माहिती", "Live", "थेट", "Loaded", "लोड झाले",
                "Syncing", "सिंक होत आहे", "Waiting", "प्रतीक्षा", "Synced", "सिंक झाले",
                "Could not open browser:", "ब्राउझर उघडता आले नाही:",
                "●  Live Firestore:", "●  Firestore थेट स्थिती:",
                "●  Loaded", "●  लोड झाले",
                "Expiry date:", "समाप्तीची तारीख:", "Process:", "प्रक्रिया:",
                "Ingredients:", "साहित्य:", "Production cost:", "उत्पादन खर्च:",
                "No batches found in Firestore yet.", "Firestore मध्ये अद्याप कोणतीही बॅच आढळली नाही.",
                "No notifications in Firestore yet.", "Firestore मध्ये अद्याप कोणतीही सूचना नाही.",
                "No orders found for this farmer.", "या शेतकऱ्यासाठी कोणतीही ऑर्डर आढळली नाही.",
                "No products added yet. Click '＋ Add Product' to add one.", "अद्याप उत्पादने जोडलेली नाहीत. उत्पादन जोडण्यासाठी '＋ उत्पादन जोडा' निवडा.",
                "No customer orders synced yet.", "ग्राहकांच्या ऑर्डर्स अद्याप सिंक झालेल्या नाहीत.",
                "Default YouTube links restored.", "YouTube च्या डीफॉल्ट लिंक्स पुन्हा सेट केल्या.",
                "Enter a valid YouTube URL first.", "प्रथम वैध YouTube URL लिहा.",
                "Describe the actual manufacturing steps followed...", "वापरलेल्या निर्मिती प्रक्रियेच्या पायऱ्या लिहा...",
                "Enter actual ingredients used...", "वापरलेले साहित्य लिहा...",
                "Enter product details, freshness, quality and storage information...", "उत्पादनाचा तपशील, ताजेपणा, गुणवत्ता आणि साठवणूक माहिती लिहा...",
                "Loading batches from backend...", "बॅकएंडमधून उत्पादन बॅच लोड होत आहेत...",
                "Only select Passed when a real quality test supports that result.", "प्रत्यक्ष गुणवत्ता चाचणीतून सिद्ध झाल्यासच उत्तीर्ण निवडा.",
                "Opening YouTube in browser...", "ब्राउझरमध्ये YouTube उघडत आहे...",
                "Orders placed for your farm, with live status and payment updates.", "तुमच्या शेतासाठी आलेल्या ऑर्डर्स, त्यांची सद्यस्थिती आणि पेमेंट अद्यतने.",
                "Products placed by customers from Cart & Payments.", "ग्राहकांनी कार्ट आणि पेमेंटमधून केलेल्या ऑर्डर्स.",
                "Revenue and expenses below are calculated from your Firestore earnings and manufacturing batch records.", "खालील उत्पन्न आणि खर्चाची गणना Firestore मधील कमाई आणि उत्पादन बॅचच्या नोंदींवरून केली आहे.",
                "Select any product to watch its YouTube tutorial video.", "YouTube मार्गदर्शक व्हिडिओ पाहण्यासाठी कोणतेही उत्पादन निवडा.",
                "Sign in with a farmer account before uploading a guide report.", "मार्गदर्शक अहवाल अपलोड करण्यापूर्वी शेतकरी खात्यात साइन इन करा.",
                "Track your sales, customer payments, and dairy business performance.", "तुमची विक्री, ग्राहकांचे पेमेंट आणि डेअरी व्यवसायाची कामगिरी पाहा.",
                "Upload failed. Check Firestore access and try again.", "अपलोड अयशस्वी झाले. Firestore प्रवेश तपासून पुन्हा प्रयत्न करा.",
                "Please double-check the price and available stock quantity before adding to catalog.", "उत्पादन सूचीमध्ये जोडण्यापूर्वी किंमत आणि उपलब्ध साठा पुन्हा तपासा.",
                "Could not open browser: ", "ब्राउझर उघडता आले नाही: ",
                "●  Cached farm data", "●  शेताची साठवलेली माहिती",
                "●  Could not load financial data:", "●  आर्थिक माहिती लोड करता आली नाही:",
                "●  Could not sync profile:", "●  प्रोफाइल सिंक करता आले नाही:",
                "●  Error uploading photo to Cloudinary.", "●  Cloudinary वर फोटो अपलोड करताना त्रुटी आली.",
                "●  Farmer account identity is missing. Please sign in again.", "●  शेतकरी खात्याची ओळख उपलब्ध नाही. कृपया पुन्हा साइन इन करा.",
                "●  Fetching products & customer orders from Firestore...", "●  Firestore मधून उत्पादने आणि ग्राहकांच्या ऑर्डर्स मिळवत आहे...",
                "●  Firestore unreachable — showing local added products.", "●  Firestore शी संपर्क होत नाही — स्थानिकरित्या जोडलेली उत्पादने दाखवत आहे.",
                "●  No signed-in user ID; showing session details.", "●  साइन इन केलेल्या वापरकर्त्याचा ID नाही; सत्राचा तपशील दाखवत आहे.",
                "●  Offline Mode  •  Local Products & Orders", "●  ऑफलाइन मोड • स्थानिक उत्पादने आणि ऑर्डर्स",
                "●  Profile not found; showing active session details.", "●  प्रोफाइल आढळले नाही; सध्याच्या सत्राचा तपशील दाखवत आहे.",
                "●  Profile saved successfully.", "●  प्रोफाइल यशस्वीरित्या जतन झाले.",
                "●  Waiting for Firestore sync...", "●  Firestore सिंकची प्रतीक्षा...",
                "✓ Cloudinary Live", "✓ Cloudinary सक्रिय",
                "guide details to Firestore...", "मार्गदर्शकाचा तपशील Firestore मध्ये जतन होत आहे...",
                "report. Admin can now view it in Reports.", "अहवाल. आता प्रशासक तो अहवाल पाहू शकतो.",
                "unknown error", "अज्ञात त्रुटी",
                "Uploaded ", "अपलोड झाले ",
                "●  Live Synced at", "●  येथे थेट सिंक झाले",
                "●  Synced ", "●  सिंक झाले ",
                "Could not save product. Please try again.", "उत्पादन जतन करता आले नाही. कृपया पुन्हा प्रयत्न करा.",
                "Could not load batches from Firestore. Please try again.", "Firestore मधून बॅच लोड करता आली नाही. कृपया पुन्हा प्रयत्न करा.",
                "Could not save manufacturing batch. Please try again.", "उत्पादन बॅच जतन करता आली नाही. कृपया पुन्हा प्रयत्न करा.",
                "Order synchronization failed. Please try again.", "ऑर्डर सिंक करता आली नाही. कृपया पुन्हा प्रयत्न करा.",
                "Could not load financial data. Please try again.", "आर्थिक माहिती लोड करता आली नाही. कृपया पुन्हा प्रयत्न करा.",
                "Profile synchronization failed. Please try again.", "प्रोफाइल सिंक करता आले नाही. कृपया पुन्हा प्रयत्न करा.",
                "Product photo upload failed. Try again.", "उत्पादनाचा फोटो अपलोड झाला नाही. पुन्हा प्रयत्न करा.",
                "Profile photo upload failed. Try again.", "प्रोफाइलचा फोटो अपलोड झाला नाही. पुन्हा प्रयत्न करा.",
                "The farmer assistant is unavailable. Check the Groq configuration and try again.", "शेतकरी सहाय्यक उपलब्ध नाही. Groq सेटिंग तपासून पुन्हा प्रयत्न करा.",
                "Could not upload the guide report. Please try again.", "मार्गदर्शक अहवाल अपलोड करता आला नाही. कृपया पुन्हा प्रयत्न करा.",
                "Could not open YouTube in your browser.", "तुमच्या ब्राउझरमध्ये YouTube उघडता आले नाही.",
                "An unexpected error occurred. Please try again.", "अनपेक्षित त्रुटी आली. कृपया पुन्हा प्रयत्न करा.",
                "and", "आणि", "the", "हे", "for", "साठी", "from", "पासून"
        ));
        HINDI.putAll(translations(
                "MY DAIRY FARM", "मेरी डेयरी", "FARMER PORTAL", "किसान पोर्टल",
                "PRODUCT CATALOG", "उत्पाद सूची", "INVENTORY CATALOG", "भंडार सूची",
                "ORDER MANAGEMENT", "ऑर्डर प्रबंधन", "VIDEO GUIDE", "वीडियो मार्गदर्शिका",
                "FARMER DASHBOARD", "किसान डैशबोर्ड", "Earnings Dashboard", "कमाई डैशबोर्ड",
                "Mentors & Instructors", "मार्गदर्शक और प्रशिक्षक", "Project Team", "प्रोजेक्ट टीम",
                "Application Information", "ऐप्लिकेशन की जानकारी", "Our Mission", "हमारा उद्देश्य", "Our Vision", "हमारी दृष्टि",
                "About Us", "हमारे बारे में", "Add your fresh organic dairy products for customers to discover and order.", "ग्राहकों के देखने और ऑर्डर करने के लिए ताज़े जैविक डेयरी उत्पाद जोड़ें।",
                "Fill in accurate pricing, stock, and product imagery.", "सही कीमत, स्टॉक और उत्पाद की तस्वीर भरें।",
                "FRESH DAIRY", "ताज़ा डेयरी", "QUALITY FIRST", "गुणवत्ता पहले", "REQUIRED FIELDS", "आवश्यक फ़ील्ड",
                "Product Name", "उत्पाद का नाम", "Available Quantity", "उपलब्ध मात्रा",
                "Upload Product Image", "उत्पाद की तस्वीर अपलोड करें", "Choose Image", "तस्वीर चुनें",
                "Image Files", "तस्वीर फ़ाइलें", "Image Error", "तस्वीर त्रुटि",
                "This image could not be opened.", "यह तस्वीर नहीं खुल सकी।", "Could not load the selected image.", "चुनी गई तस्वीर लोड नहीं हो सकी।",
                "Missing Information", "जानकारी अधूरी है", "Please fill in all required fields.", "कृपया सभी आवश्यक फ़ील्ड भरें।",
                "Invalid Number", "अमान्य संख्या", "Price and quantity must be positive numbers.", "कीमत और मात्रा शून्य से अधिक होनी चाहिए।",
                "Cloudinary upload failed.", "Cloudinary पर अपलोड विफल हुआ।",
                "Product Added", "उत्पाद जोड़ा गया", "Could not save product.", "उत्पाद सहेजा नहीं जा सका।",
                "Product Description", "उत्पाद का विवरण", "Financial Overview", "वित्तीय सारांश",
                "Last 7 Days", "पिछले ७ दिन", "Last 30 Days", "पिछले ३० दिन", "Last 6 Months", "पिछले ६ महीने", "This Year", "इस वर्ष",
                "TOTAL REVENUE", "कुल आय", "TOTAL EXPENSES", "कुल खर्च", "NET PROFIT", "शुद्ध लाभ",
                "ORDERS SOLD", "बेचे गए ऑर्डर", "Period", "अवधि", "Amount (₹)", "राशि (₹)",
                "Revenue vs Expenses", "आय बनाम खर्च", "Revenue Analytics", "आय विश्लेषण",
                "Recorded Production Costs", "दर्ज उत्पादन लागत", "Where Money Goes", "खर्च का विवरण",
                "Net Profit by Period", "अवधि के अनुसार शुद्ध लाभ", "Recent Transactions", "हाल के लेन-देन",
                "DESCRIPTION", "विवरण", "DATE", "तारीख", "STATUS", "स्थिति", "AMOUNT", "राशि",
                "Recent Activity", "हाल की गतिविधि", "Total Products", "कुल उत्पाद", "Total Stock", "कुल स्टॉक",
                "Total Orders", "कुल ऑर्डर", "Total Earnings", "कुल कमाई", "Open Profile", "प्रोफ़ाइल खोलें",
                "Upload Profile Photo", "प्रोफ़ाइल तस्वीर अपलोड करें", "Remove Photo", "तस्वीर हटाएं",
                "Choose Profile Photo", "प्रोफ़ाइल तस्वीर चुनें", "Good Morning", "सुप्रभात",
                "You will exit the Farmer Dashboard.", "आप किसान डैशबोर्ड से बाहर निकलेंगे।",
                "Are you sure you want to logout?", "क्या आप लॉग आउट करना चाहते हैं?",
                "All Orders", "सभी ऑर्डर", "Pending", "लंबित", "Cancelled", "रद्द",
                "Orders for Your Farm", "आपके खेत के ऑर्डर", "Farmer Notifications", "किसान सूचनाएं",
                "No notifications in Firestore yet.", "Firestore में अभी तक कोई सूचना नहीं है।",
                "No orders found for this farmer.", "इस किसान के लिए कोई ऑर्डर नहीं मिला।",
                "Customer Order Details", "ग्राहक ऑर्डर का विवरण", "Customer Name", "ग्राहक का नाम",
                "Farmer Share (100%)", "किसान का हिस्सा (१००%)", "Transport 20% Fee", "परिवहन शुल्क २०%",
                "Payment Status", "भुगतान की स्थिति", "Order Status", "ऑर्डर की स्थिति",
                "Delivery Address", "डिलीवरी का पता", "Are you sure you want to reject this customer order?", "क्या आप इस ग्राहक का ऑर्डर अस्वीकार करना चाहते हैं?",
                "Listed dairy products", "सूचीबद्ध डेयरी उत्पाद", "Available Stock", "उपलब्ध स्टॉक",
                "Low Stock", "कम स्टॉक", "Items needing restock", "फिर से स्टॉक भरने वाले उत्पाद",
                "Fetching products & customer orders from Firestore...", "Firestore से उत्पाद और ग्राहक के ऑर्डर प्राप्त हो रहे हैं...",
                "No products added yet. Click '＋ Add Product' to add one.", "अभी तक कोई उत्पाद नहीं जोड़ा गया है। उत्पाद जोड़ने के लिए '＋ उत्पाद जोड़ें' चुनें।",
                "Edit Product", "उत्पाद संपादित करें", "Edit Product Details", "उत्पाद का विवरण संपादित करें",
                "Product name:", "उत्पाद का नाम:", "Delete Product", "उत्पाद हटाएं",
                "New Dairy Product", "नया डेयरी उत्पाद", "Product Price", "उत्पाद की कीमत",
                "Enter product price", "उत्पाद की कीमत दर्ज करें", "Product Stock", "उत्पाद स्टॉक",
                "Enter available stock", "उपलब्ध स्टॉक दर्ज करें",
                "Product Manufacturing", "उत्पाद निर्माण", "RAW MILK", "कच्चा दूध",
                "Milk Tracking", "दूध का रिकॉर्ड", "Batch Management", "बैच प्रबंधन",
                "Create Manufacturing Batch", "निर्माण बैच बनाएं", "Unique Batch ID", "अद्वितीय बैच आईडी",
                "Farm / Farmer Name", "खेत / किसान का नाम", "Milk Used (Litres)", "इस्तेमाल किया दूध (लीटर)",
                "Quantity Produced (kg/L)", "उत्पादित मात्रा (किलो/लीटर)", "Production Cost (₹)", "उत्पादन लागत (₹)",
                "Production Timeline", "उत्पादन समयरेखा", "Manufacturing Date", "निर्माण की तारीख",
                "Expiry / Best Before Date", "समाप्ति / उपयोग की अंतिम तारीख", "Ingredients & Process", "सामग्री और प्रक्रिया",
                "Select process type", "प्रक्रिया का प्रकार चुनें", "Enter actual ingredients used...", "इस्तेमाल की गई सामग्री दर्ज करें...",
                "Describe the actual manufacturing steps followed...", "निर्माण के चरणों का विवरण दें...",
                "Quality & Authenticity", "गुणवत्ता और प्रामाणिकता", "Not Tested", "जांच नहीं हुई",
                "Test Pending", "जांच लंबित", "Passed", "उत्तीर्ण", "Failed", "विफल",
                "I have supporting evidence for this quality status", "मेरे पास इस गुणवत्ता स्थिति का प्रमाण है",
                "Only select Passed when a real quality test supports that result.", "वास्तविक गुणवत्ता जांच का प्रमाण होने पर ही उत्तीर्ण चुनें।",
                "Quality Test Status", "गुणवत्ता जांच की स्थिति", "Manufacturing Photos", "निर्माण की तस्वीरें",
                "Upload Batch Photo", "बैच की तस्वीर अपलोड करें", "Save Manufacturing Batch", "निर्माण बैच सहेजें",
                "Clear Form", "फ़ॉर्म साफ़ करें", "Recent Manufacturing Batches", "हाल के निर्माण बैच",
                "Loading batches from backend...", "बैकएंड से बैच लोड हो रहे हैं...",
                "Choose Manufacturing Photo", "निर्माण की तस्वीर चुनें",
                "Please complete all required fields.", "कृपया सभी आवश्यक फ़ील्ड भरें।",
                "Expiry date cannot be earlier than manufacturing date.", "समाप्ति की तारीख निर्माण की तारीख से पहले नहीं हो सकती।",
                "Dairy Assistant", "डेयरी सहायक", "Ask Dairy Assistant", "डेयरी सहायक से पूछें",
                "Farm summary", "खेत का सारांश", "How to make paneer?", "पनीर कैसे बनाएं?",
                "Type your question...", "अपना प्रश्न लिखें...", "Typing...", "जवाब तैयार हो रहा है...",
                "Namaste! 🐄 I'm your dairy assistant. Ask me about your farm, milk products, or say \"open earnings\".", "नमस्ते! 🐄 मैं आपका डेयरी सहायक हूं। अपने खेत या डेयरी उत्पादों के बारे में पूछें।",
                "Select Farmer Profile Photo", "किसान प्रोफ़ाइल की तस्वीर चुनें",
                "Local / Default Photo", "स्थानीय / डिफ़ॉल्ट तस्वीर", "Local Photo Active", "स्थानीय तस्वीर सक्रिय",
                "Syncing profile from Firestore...", "Firestore से प्रोफ़ाइल सिंक हो रही है...",
                "Profile synced with Firestore.", "Firestore के साथ प्रोफ़ाइल सिंक हुई।",
                "Please enter your full name.", "कृपया अपना पूरा नाम दर्ज करें।",
                "Saving profile to Firestore...", "Firestore में प्रोफ़ाइल सहेजी जा रही है...",
                "Profile saved successfully.", "प्रोफ़ाइल सफलतापूर्वक सहेजी गई।",
                "OK", "ठीक है", "Yes", "हाँ", "Close", "बंद करें",
                "Production", "उत्पादन", "Batch", "बैच", "Quality", "गुणवत्ता",
                "Search", "खोजें", "Description", "विवरण", "Category", "श्रेणी",
                "Upload", "अपलोड", "Select", "चुनें", "Choose", "चुनें",
                "Error", "त्रुटि", "Success", "सफल", "Failed", "विफल",
                "Milk", "दूध", "Paneer", "पनीर", "Ghee", "घी", "Curd", "दही",
                "Butter", "मक्खन", "Cheese", "चीज", "Buttermilk", "छाछ",
                "Other", "अन्य", "Per Litre", "प्रति लीटर", "Per Kg", "प्रति किलो",
                "Per 500 g", "प्रति ५०० ग्राम", "Per 250 g", "प्रति २५० ग्राम", "Per Piece", "प्रति नग",
                "Litre", "लीटर", "Gram", "ग्राम", "Pieces", "नग",
                "Last 7 Days", "पिछले ७ दिन", "Last 30 Days", "पिछले ३० दिन",
                "Last 6 Months", "पिछले ६ महीने", "This Year", "इस वर्ष",
                "All Orders", "सभी ऑर्डर", "Pending", "लंबित", "Processing", "प्रक्रिया में",
                "Ready", "तैयार", "Delivered", "डिलीवर", "Cancelled", "रद्द",
                "Not Tested", "जांच नहीं हुई", "Test Pending", "जांच लंबित",
                "Traditional Method", "पारंपरिक तरीका", "Machine-assisted Process", "मशीन-सहायता प्रक्रिया",
                "My Dairy Farm — Farmer Dashboard", "मेरी डेयरी — किसान डैशबोर्ड",
                "Choose Profile Photo", "प्रोफ़ाइल तस्वीर चुनें",
                "●  Live Synced at", "●  लाइव सिंक हुआ",
                "●  Offline Mode", "●  ऑफ़लाइन मोड", "●  Syncing live farm data...", "●  खेत का डेटा लाइव सिंक हो रहा है...",
                "●  Syncing orders & notifications from Firestore...", "●  Firestore से ऑर्डर और सूचनाएं सिंक हो रही हैं...",
                "●  Syncing earnings from Firestore...", "●  Firestore से कमाई सिंक हो रही है...",
                "●  Loading orders from Firestore...", "●  Firestore से ऑर्डर लोड हो रहे हैं...",
                "●  Loading farmer products...", "●  किसान के उत्पाद लोड हो रहे हैं...",
                "●  Fetching products & customer orders from Firestore...", "●  Firestore से उत्पाद और ग्राहक के ऑर्डर प्राप्त हो रहे हैं...",
                "●  Uploading photo to Cloudinary...", "●  Cloudinary पर तस्वीर अपलोड हो रही है...",
                "●  Photo uploaded to Cloudinary. Saving to Firestore...", "●  तस्वीर Cloudinary पर अपलोड हुई। Firestore में सहेजी जा रही है...",
                "●  Photo uploaded to Cloudinary; saving product...", "●  तस्वीर Cloudinary पर अपलोड हुई; उत्पाद सहेजा जा रहा है...",
                "●  Uploading product photo to Cloudinary...", "●  उत्पाद की तस्वीर Cloudinary पर अपलोड हो रही है...",
                "●  Firestore sync failed:", "●  Firestore सिंक विफल:",
                "●  Could not load financial data:", "●  वित्तीय जानकारी लोड नहीं हो सकी:",
                "Dairy", "डेयरी", "Fresh farm product", "खेत का ताज़ा उत्पाद",
                "Confirmed", "पुष्टि हुई", "No photo selected", "कोई तस्वीर नहीं चुनी गई",
                "Synced with Firestore", "Firestore के साथ सिंक हुआ",
                "Choose", "चुनें", "No", "नहीं", "Yes", "हाँ", "Close", "बंद करें",
                "A dairy farm management application for keeping products, orders, production, and earnings together.", "उत्पादों, ऑर्डर, उत्पादन और कमाई को एक साथ रखने वाला डेयरी फार्म प्रबंधन ऐप।",
                "Accepting an order credits Farmer Earnings; Transport earnings are credited after delivery.", "ऑर्डर स्वीकार करने पर किसान की कमाई में राशि जुड़ती है; परिवहन की कमाई डिलीवरी के बाद जुड़ती है।",
                "Are you sure you want to reject this customer order?", "क्या आप इस ग्राहक का ऑर्डर अस्वीकार करना चाहते हैं?",
                "Could not open browser:", "ब्राउज़र नहीं खुल सका:",
                "Default YouTube links restored.", "YouTube की डिफ़ॉल्ट लिंक फिर से सेट की गईं।",
                "Enter a valid YouTube URL first.", "पहले वैध YouTube URL दर्ज करें।",
                "Enter product details, freshness, quality and storage information...", "उत्पाद का विवरण, ताज़गी, गुणवत्ता और भंडारण की जानकारी दर्ज करें...",
                "From fresh milk to quality dairy products — log every batch with full transparency.", "ताज़े दूध से गुणवत्तापूर्ण डेयरी उत्पादों तक — हर बैच का पूरा रिकॉर्ड रखें।",
                "Manage your fresh dairy products, live stock, and customer orders effortlessly.", "अपने ताज़े डेयरी उत्पाद, स्टॉक और ग्राहक के ऑर्डर आसानी से प्रबंधित करें।",
                "Manage your fresh dairy products, prices, stock, and live customer orders.", "अपने ताज़े डेयरी उत्पाद, कीमतें, स्टॉक और ग्राहक के ऑर्डर प्रबंधित करें।",
                "No batches found in Firestore yet.", "Firestore में अभी तक कोई बैच नहीं मिला।",
                "Opening YouTube in browser...", "ब्राउज़र में YouTube खुल रहा है...",
                "Orders placed for your farm, with live status and payment updates.", "आपके खेत के ऑर्डर, उनकी स्थिति और भुगतान अपडेट।",
                "Paste YouTube video link...", "YouTube वीडियो लिंक पेस्ट करें...",
                "Products placed by customers from Cart & Payments.", "ग्राहकों द्वारा कार्ट और भुगतान से किए गए ऑर्डर।",
                "Revenue and expenses below are calculated from your Firestore earnings and manufacturing batch records.", "नीचे की आय और खर्च की गणना Firestore की कमाई और उत्पादन रिकॉर्ड से की जाती है।",
                "Select any product to watch its YouTube tutorial video.", "YouTube मार्गदर्शक वीडियो देखने के लिए कोई उत्पाद चुनें।",
                "Sign in with a farmer account before uploading a guide report.", "गाइड रिपोर्ट अपलोड करने से पहले किसान खाते में साइन इन करें।",
                "Track your sales, customer payments, and dairy business performance.", "अपनी बिक्री, ग्राहक भुगतान और डेयरी व्यवसाय का प्रदर्शन देखें।",
                "Upload failed. Check Firestore access and try again.", "अपलोड विफल हुआ। Firestore पहुंच जांचें और फिर प्रयास करें।",
                "Please double-check the price and available stock quantity before adding to catalog.", "सूची में जोड़ने से पहले कीमत और उपलब्ध स्टॉक दोबारा जांचें।",
                "Institute", "संस्थान", "Project Team Member", "प्रोजेक्ट टीम सदस्य",
                "New", "नया", "Order #", "ऑर्डर #",
                "Expiry", "समाप्ति", "Process", "प्रक्रिया", "Ingredients", "सामग्री",
                "Images", "तस्वीरें", "PAID", "भुगतान हुआ", "SUCCESS", "सफल",
                "RECEIVED", "प्राप्त", "COMPLETED", "पूरा", "PROCESSING", "प्रक्रिया में",
                "READY", "तैयार", "DELIVERED", "डिलीवर", "CANCELLED", "रद्द",
                "REJECTED", "अस्वीकृत", "PENDING", "लंबित", "CONFIRMED", "पुष्टि हुई",
                "ACCEPTED", "स्वीकार किया", "WAITING_FOR_TRANSPORT", "परिवहन की प्रतीक्षा",
                "WAITING_TRANSPORT", "परिवहन की प्रतीक्षा", "PENDING_FARMER_APPROVAL", "किसान की मंज़ूरी लंबित",
                "WAITING_FARMER_APPROVAL", "किसान की मंज़ूरी लंबित", "READY_FOR_PICKUP", "पिकअप के लिए तैयार",
                "ORDER_CONFIRMED", "ऑर्डर की पुष्टि हुई", "ORDER_READY_FOR_FARMER", "किसान के लिए ऑर्डर तैयार",
                "PENDING_TRANSPORT", "परिवहन लंबित", "PENDING_PAYMENT", "भुगतान लंबित", "PENDING_PA", "भुगतान लंबित",
                "produced", "उत्पादित", "used", "इस्तेमाल किया गया", "cost", "लागत",
                "Uploaded", "अपलोड हुआ", "Uploading", "अपलोड हो रहा है",
                "unknown", "अज्ञात", "Local", "स्थानीय", "Cached", "कैश किया गया",
                "data", "डेटा", "Live", "लाइव", "Loaded", "लोड हुआ", "Synced", "सिंक हुआ",
                "Syncing", "सिंक हो रहा है", "Waiting", "प्रतीक्षा", "synced", "सिंक हुआ",
                "Could", "नहीं", "not", "नहीं", "found", "मिला", "active", "सक्रिय",
                "with", "के साथ", "this", "इस", "placed", "किए गए", "customers", "ग्राहकों",
                "before", "पहले", "guide", "मार्गदर्शिका", "business", "व्यवसाय",
                "payments", "भुगतान", "sales", "बिक्री", "tutorial", "मार्गदर्शक",
                "any", "कोई", "its", "इसके", "watch", "देखें", "valid", "वैध",
                "Paste", "पेस्ट करें", "Opening", "खुल रहा है", "Check", "जांचें", "try", "प्रयास करें",
                "every", "हर", "full", "पूरा", "log", "दर्ज करें", "with", "के साथ",
                "details", "विवरण", "freshness", "ताज़गी", "storage", "भंडारण",
                "Are", "क्या", "sure", "निश्चित", "want", "चाहते", "you", "आप",
                "Accepting", "स्वीकार करने पर", "after", "के बाद", "credited", "जमा",
                "credits", "जमा करता है", "Transport", "परिवहन", "admin", "प्रशासक",
                "can", "सकता है", "now", "अब", "view", "देख", "Uploading", "अपलोड हो रहा है",
                "No", "नहीं", "orders", "ऑर्डर", "batches", "बैच", "notifications", "सूचनाएं",
                "●  Could not load financial data:", "●  वित्तीय जानकारी लोड नहीं हो सकी:",
                "●  Could not sync profile:", "●  प्रोफ़ाइल सिंक नहीं हो सकी:",
                "●  Firestore unreachable — showing local added products.", "●  Firestore उपलब्ध नहीं — स्थानीय उत्पाद दिखाए जा रहे हैं।",
                "●  No signed-in user ID; showing session details.", "●  साइन इन उपयोगकर्ता ID नहीं है; सत्र की जानकारी दिखाई जा रही है।",
                "●  Offline Mode  •  Local Products & Orders", "●  ऑफ़लाइन मोड • स्थानीय उत्पाद और ऑर्डर",
                "●  Profile not found; showing active session details.", "●  प्रोफ़ाइल नहीं मिली; सक्रिय सत्र की जानकारी दिखाई जा रही है।",
                "●  Profile saved successfully.", "●  प्रोफ़ाइल सफलतापूर्वक सहेजी गई।",
                "●  Waiting for Firestore sync...", "●  Firestore सिंक की प्रतीक्षा...",
                "●  Live Firestore:", "●  Firestore लाइव स्थिति:",
                "●  Loaded", "●  लोड हुए",
                "●  Cached farm data", "●  कैश किया गया खेत का डेटा",
                "✓ Cloudinary Live", "✓ Cloudinary सक्रिय",
                "guide details to Firestore...", "मार्गदर्शिका का विवरण Firestore में...",
                "report. Admin can now view it in Reports.", "रिपोर्ट। अब प्रशासक इसे रिपोर्ट में देख सकते हैं।",
                "Uploaded ", "अपलोड हुआ ",
                "Expiry date:", "समाप्ति की तारीख:", "Process:", "प्रक्रिया:",
                "Ingredients:", "सामग्री:", "Production cost:", "उत्पादन लागत:",
                "Could not save product. Please try again.", "उत्पाद सहेजा नहीं जा सका। कृपया फिर प्रयास करें।",
                "Could not load batches from Firestore. Please try again.", "Firestore से बैच लोड नहीं हो सके। कृपया फिर प्रयास करें।",
                "Could not save manufacturing batch. Please try again.", "निर्माण बैच सहेजा नहीं जा सका। कृपया फिर प्रयास करें।",
                "Order synchronization failed. Please try again.", "ऑर्डर सिंक नहीं हो सके। कृपया फिर प्रयास करें।",
                "Could not load financial data. Please try again.", "वित्तीय जानकारी लोड नहीं हो सकी। कृपया फिर प्रयास करें।",
                "Profile synchronization failed. Please try again.", "प्रोफ़ाइल सिंक नहीं हो सकी। कृपया फिर प्रयास करें।",
                "Product photo upload failed. Try again.", "उत्पाद की तस्वीर अपलोड नहीं हुई। फिर प्रयास करें।",
                "Profile photo upload failed. Try again.", "प्रोफ़ाइल की तस्वीर अपलोड नहीं हुई। फिर प्रयास करें।",
                "The farmer assistant is unavailable. Check the Groq configuration and try again.", "किसान सहायक उपलब्ध नहीं है। Groq सेटिंग जांचें और फिर प्रयास करें।",
                "Could not upload the guide report. Please try again.", "गाइड रिपोर्ट अपलोड नहीं हो सकी। कृपया फिर प्रयास करें।",
                "Could not open YouTube in your browser.", "आपके ब्राउज़र में YouTube नहीं खुल सका।",
                "An unexpected error occurred. Please try again.", "अनपेक्षित त्रुटि हुई। कृपया फिर प्रयास करें।",
                "e.g. Fresh Cow Milk", "उदाहरण: ताज़ा गाय का दूध",
                "Farmer Share", "किसान का हिस्सा", "Share", "हिस्सा",
                "Farmer account identity is missing. Please sign in again.", "किसान खाते की पहचान उपलब्ध नहीं है। कृपया फिर साइन इन करें।",
                "●  Farmer account identity is missing. Please sign in again.", "●  किसान खाते की पहचान उपलब्ध नहीं है। कृपया फिर साइन इन करें।",
                "and", "और", "the", "यह", "for", "के लिए", "from", "से"
        ));
    }
    private static volatile Language language = loadLanguage();
    private static boolean applyingTranslation;
    private static Locale originalDefaultLocale;
    private static boolean active;

    private FarmerLanguage() {
    }

    static Language getLanguage() {
        return language;
    }

    static void logError(String context, Throwable error) {
        if (error != null) {
            System.err.println(context + ": " + error.getMessage());
        }
    }

    static DateTimeFormatter dateFormatter(String pattern) {
        return DateTimeFormatter.ofPattern(pattern, getLocale());
    }

    private static Locale getLocale() {
        return switch (language) {
            case MARATHI -> Locale.forLanguageTag("mr-IN");
            case HINDI -> Locale.forLanguageTag("hi-IN");
            default -> Locale.ENGLISH;
        };
    }

    static void activate() {
        if (!active) {
            originalDefaultLocale = Locale.getDefault();
            active = true;
        }
        Locale.setDefault(getLocale());
    }

    static void deactivate() {
        if (active && originalDefaultLocale != null) {
            Locale.setDefault(originalDefaultLocale);
        }
        active = false;
        originalDefaultLocale = null;
    }

    static void setLanguage(Language selected) {
        if (selected == null) {
            return;
        }
        language = selected;
        PREFERENCES.put(PREFERENCE_KEY, selected.name());
        if (active) {
            Locale.setDefault(getLocale());
        }
        synchronized (LABEL_TEXT) {
            for (Map.Entry<Node, String> entry : LABEL_TEXT.entrySet()) {
                updateLabel(entry.getKey(), entry.getValue());
            }
        }
        synchronized (PROMPT_TEXT) {
            for (Map.Entry<Node, String> entry : PROMPT_TEXT.entrySet()) {
                updatePrompt(entry.getKey(), entry.getValue());
            }
        }
        synchronized (CHART_TITLES) {
            for (Map.Entry<Chart, String> entry : CHART_TITLES.entrySet()) {
                entry.getKey().setTitle(translate(entry.getValue()));
            }
        }
        synchronized (AXIS_LABELS) {
            for (Map.Entry<Axis<?>, String> entry : AXIS_LABELS.entrySet()) {
                entry.getKey().setLabel(translate(entry.getValue()));
            }
        }
        synchronized (TOOLTIP_TEXT) {
            for (Map.Entry<Tooltip, String> entry : TOOLTIP_TEXT.entrySet()) {
                entry.getKey().setText(translate(entry.getValue()));
            }
        }
        synchronized (MENU_TEXT) {
            for (Map.Entry<MenuItem, String> entry : MENU_TEXT.entrySet()) {
                applyingTranslation = true;
                entry.getKey().setText(translate(entry.getValue()));
                applyingTranslation = false;
            }
        }
        synchronized (STAGE_TITLES) {
            for (Map.Entry<Stage, String> entry : STAGE_TITLES.entrySet()) {
                entry.getKey().setTitle(translate(entry.getValue()));
            }
        }
    }

    static void apply(Node node) {
        if (node == null) {
            return;
        }
        if (node instanceof Labeled labeled) {
            observeLabel(labeled);
        }
        if (node instanceof TextInputControl input) {
            observePrompt(input);
        }
        if (node instanceof ComboBox<?> comboBox) {
            observeComboBox(comboBox);
            observePrompt(comboBox);
        }
        if (node instanceof Chart chart) {
            observeChart(chart);
        }
        if (node instanceof Parent parent) {
            synchronized (OBSERVED_PARENTS) {
                if (!OBSERVED_PARENTS.containsKey(parent)) {
                    OBSERVED_PARENTS.put(parent, Boolean.TRUE);
                    parent.getChildrenUnmodifiable().addListener((ListChangeListener<Node>) change -> {
                        while (change.next()) {
                            for (Node child : change.getAddedSubList()) {
                                apply(child);
                            }
                        }
                    });
                }
            }
            for (Node child : parent.getChildrenUnmodifiable()) {
                apply(child);
            }
        }
    }

    static String translate(String source) {
        if (source == null || language == Language.ENGLISH) {
            return source;
        }
        Map<String, String> dictionary = language == Language.MARATHI ? MARATHI : HINDI;
        List<String> keys = new ArrayList<>(dictionary.keySet());
        keys.sort(Comparator.comparingInt(String::length).reversed());
        String result = source;
        for (String key : keys) {
            if (key.contains(" ")) {
                result = replace(result, key, dictionary.get(key));
            }
        }
        for (String key : keys) {
            if (!key.contains(" ")) {
                result = replace(result, key, dictionary.get(key));
            }
        }
        return result;
    }

    static void translateDialog(Dialog<?> dialog) {
        if (dialog == null) {
            return;
        }
        dialog.setTitle(translate(dialog.getTitle()));
        DialogPane pane = dialog.getDialogPane();
        if (pane.getHeaderText() != null) {
            pane.setHeaderText(translate(pane.getHeaderText()));
        }
        if (pane.getContentText() != null) {
            pane.setContentText(translate(pane.getContentText()));
        }
        apply(pane);
        for (ButtonType type : pane.getButtonTypes()) {
            Node buttonNode = pane.lookupButton(type);
            if (buttonNode instanceof Button button) {
                button.setText(translate(button.getText()));
            }
        }
    }

    static void apply(Tooltip tooltip) {
        if (tooltip == null || TOOLTIP_TEXT.containsKey(tooltip)) {
            return;
        }
        String original = tooltip.getText();
        TOOLTIP_TEXT.put(tooltip, original);
        tooltip.setText(translate(original));
    }

    static void apply(MenuItem item) {
        if (item == null || MENU_TEXT.containsKey(item)) {
            return;
        }
        String original = item.getText();
        MENU_TEXT.put(item, original);
        item.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!applyingTranslation) {
                MENU_TEXT.put(item, newValue);
                applyingTranslation = true;
                item.setText(translate(newValue));
                applyingTranslation = false;
            }
        });
        applyingTranslation = true;
        item.setText(translate(original));
        applyingTranslation = false;
        if (item instanceof Menu menu) {
            for (MenuItem child : menu.getItems()) {
                apply(child);
            }
        }
    }

    static void apply(Stage stage) {
        if (stage == null || STAGE_TITLES.containsKey(stage)) {
            return;
        }
        String original = stage.getTitle();
        STAGE_TITLES.put(stage, original);
        stage.setTitle(translate(original));
    }

    private static void observeChart(Chart chart) {
        if (!CHART_TITLES.containsKey(chart)) {
            String title = chart.getTitle();
            CHART_TITLES.put(chart, title);
        }
        chart.setTitle(translate(CHART_TITLES.get(chart)));
        if (chart instanceof javafx.scene.chart.XYChart<?, ?> xyChart) {
            observeAxis(xyChart.getXAxis());
            observeAxis(xyChart.getYAxis());
        }
    }

    private static void observeAxis(Axis<?> axis) {
        if (!AXIS_LABELS.containsKey(axis)) {
            AXIS_LABELS.put(axis, axis.getLabel());
        }
        axis.setLabel(translate(AXIS_LABELS.get(axis)));
    }

    private static void observeLabel(Labeled labeled) {
        if (!LABEL_TEXT.containsKey(labeled)) {
            String original = labeled.getText();
            LABEL_TEXT.put(labeled, original);
            labeled.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!applyingTranslation) {
                    LABEL_TEXT.put(labeled, newValue);
                    updateLabel(labeled, newValue);
                }
            });
        }
        updateLabel(labeled, LABEL_TEXT.get(labeled));
    }

    private static void observePrompt(TextInputControl input) {
        observePromptProperty(input, input.promptTextProperty());
    }

    private static void observePrompt(ComboBox<?> comboBox) {
        observePromptProperty(comboBox, comboBox.promptTextProperty());
    }

    private static void observePromptProperty(Node node, javafx.beans.property.StringProperty promptProperty) {
        if (!PROMPT_TEXT.containsKey(node)) {
            String original = promptProperty.get();
            PROMPT_TEXT.put(node, original);
            promptProperty.addListener((observable, oldValue, newValue) -> {
                if (!applyingTranslation) {
                    PROMPT_TEXT.put(node, newValue);
                    updatePrompt(node, newValue);
                }
            });
        }
        updatePrompt(node, PROMPT_TEXT.get(node));
    }

    private static void updateLabel(Node node, String original) {
        if (node instanceof Labeled labeled && original != null) {
            applyingTranslation = true;
            labeled.setText(translate(original));
            applyingTranslation = false;
        }
    }

    private static void updatePrompt(Node node, String original) {
        if (original == null) {
            return;
        }
        if (node instanceof TextInputControl input) {
            applyingTranslation = true;
            input.setPromptText(translate(original));
            applyingTranslation = false;
        } else if (node instanceof ComboBox<?> comboBox) {
            applyingTranslation = true;
            comboBox.setPromptText(translate(original));
            applyingTranslation = false;
        }
    }

    private static <T> void observeComboBox(ComboBox<T> comboBox) {
        synchronized (OBSERVED_COMBO_BOXES) {
            if (OBSERVED_COMBO_BOXES.containsKey(comboBox)) {
                return;
            }
            OBSERVED_COMBO_BOXES.put(comboBox, Boolean.TRUE);
        }
        StringConverter<T> originalConverter = comboBox.getConverter();
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(T value) {
                if (value == null) {
                    return "";
                }
                String text = originalConverter == null ? value.toString() : originalConverter.toString(value);
                return translate(text);
            }

            @Override
            public T fromString(String value) {
                return originalConverter == null ? null : originalConverter.fromString(value);
            }
        });
    }

    private static String replace(String source, String english, String translated) {
        StringBuilder expression = new StringBuilder();
        if (Character.isLetterOrDigit(english.charAt(0))) {
            expression.append("(?<![\\p{L}\\p{N}_])");
        }
        expression.append(Pattern.quote(english));
        if (Character.isLetterOrDigit(english.charAt(english.length() - 1))) {
            expression.append("(?![\\p{L}\\p{N}_])");
        }
        Pattern pattern = Pattern.compile(expression.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = pattern.matcher(source);
        return matcher.replaceAll(Matcher.quoteReplacement(translated));
    }

    private static Language loadLanguage() {
        try {
            return Language.valueOf(PREFERENCES.get(PREFERENCE_KEY, Language.ENGLISH.name()));
        } catch (IllegalArgumentException ex) {
            return Language.ENGLISH;
        }
    }

    private static Map<String, String> translations(String... pairs) {
        Map<String, String> result = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put(pairs[i], pairs[i + 1]);
        }
        return result;
    }
}
