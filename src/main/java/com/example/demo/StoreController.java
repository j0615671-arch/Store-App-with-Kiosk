package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;

class Ingredient {
    String name;
    double maxStock;
    double currentStock;

    public Ingredient(String name, double maxStock, double currentStock) {
        this.name = name;
        this.maxStock = maxStock;
        this.currentStock = currentStock;
    }

    public void deduct(double amount) {
        this.currentStock -= amount;
        if (this.currentStock < 0) this.currentStock = 0;
    }

    public void add(double amount) {
        this.currentStock += amount;
        if (this.currentStock > this.maxStock) this.currentStock = this.maxStock;
    }
}

class MenuItem {
    String name;
    String description;
    int calories;
    int price;
    int stock;

    public MenuItem(String name, String description, int calories, int price, int stock) {
        this.name = name;
        this.description = description;
        this.calories = calories;
        this.price = price;
        this.stock = stock;
    }
}

class CartItem {
    MenuItem menu;
    int count;

    public CartItem(MenuItem menu, int count) {
        this.menu = menu;
        this.count = count;
    }
}

class Staff {
    String name;
    int hourlyRate;
    int workHours;

    public Staff(String name, int hourlyRate, int workHours) {
        this.name = name;
        this.hourlyRate = hourlyRate;
        this.workHours = workHours;
    }

    public int calculateSalary() {
        return this.hourlyRate * this.workHours;
    }
}

@RestController
public class StoreController {

    private List<MenuItem> menuList = new ArrayList<>();
    private List<CartItem> cartList = new ArrayList<>();
    private List<Staff> staffList = new ArrayList<>();
    private List<String> lastOrderHistory = new ArrayList<>(); // 최근 결제 내역 저장용
    private Ingredient pork = new Ingredient("국내산 돼지고기", 500.0, 300.0);
    private long totalSales = 1500000;
    private List<String> ledgerLogs = new ArrayList<>();

    public StoreController() {
        menuList.add(new MenuItem("묵은지 돼지 김치찌개", "얼큰한 대표 메뉴", 650, 9000, 3));
        menuList.add(new MenuItem("치즈 계란말이", "수제 계란말이", 450, 8000, 5));
        staffList.add(new Staff("김알바", 10000, 40));
        ledgerLogs.add("시스템 초기화 및 가동 완료");
    }

    // ==========================================
    // 🖥️ [파트 1] 고객용 키오스크 (관리자 접근 불가)
    // ==========================================
    @GetMapping("/kiosk")
    public String kioskPage() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>스마트 키오스크</title>")
          .append("<style>")
          .append("body { font-family: sans-serif; background: #f4f7f6; padding: 30px; text-align: center; }")
          .append(".menu-container { display: flex; justify-content: center; gap: 20px; flex-wrap: wrap; margin-bottom: 20px; }")
          .append(".card { background: white; width: 250px; border-radius: 10px; padding: 15px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); text-align: left; }")
          .append(".cart-box { background: white; max-width: 500px; margin: 0 auto; border-radius: 10px; padding: 20px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); text-align: left; }")
          .append(".btn { background: #3498db; color: white; padding: 6px 12px; border-radius: 4px; text-decoration: none; display: inline-block; font-size: 13px; font-weight: bold; }")
          .append("</style></head><body>")
          .append("<h1>🖥️ 스마트 무인 키오스크</h1>")
          .append("<div class='menu-container'>");

        for (int i = 0; i < menuList.size(); i++) {
            MenuItem item = menuList.get(i);
            sb.append("<div class='card'>")
              .append("<h3>").append(item.name).append("</h3>")
              .append("<p style='font-size:12px; color:#666;'>").append(item.description).append("</p>")
              .append("<p style='color:#e74c3c; font-weight:bold;'>").append(item.price).append("원</p>")
              .append("<p style='font-size:11px; color:#888;'>재고: ").append(item.stock).append("개</p>")
              .append("<a href='/add-cart?index=").append(i).append("' class='btn'>담기</a>")
              .append("</div>");
        }
        sb.append("</div>");

        sb.append("<div class='cart-box'><h3>🛒 나의 장바구니</h3>");
        int totalAmount = 0;
        if (cartList.isEmpty()) {
            sb.append("<p style='color:#999;'>장바구니가 비어 있습니다.</p>");
        } else {
            sb.append("<ul>");
            for (CartItem ci : cartList) {
                int sum = ci.menu.price * ci.count;
                totalAmount += sum;
                sb.append("<li>").append(ci.menu.name).append(" x ").append(ci.count).append(" = ").append(sum).append("원</li>");
            }
            sb.append("</ul><p><b>총 금액: ").append(totalAmount).append("원</b></p>")
              .append("<a href='/checkout' class='btn' style='background:#27ae60; display:block; text-align:center;'>결제하기</a>");
        }
        sb.append("</div><br><a href='/receipt' class='btn' style='background:#9b59b6;'>📄 최근 주문 및 결제 내역 확인하기</a></body></html>");
        return sb.toString();
    }

    @GetMapping("/add-cart")
    public String addCart(@RequestParam int index) {
        if (index >= 0 && index < menuList.size()) {
            MenuItem item = menuList.get(index);
            if (item.stock > 0) {
                boolean found = false;
                for (CartItem ci : cartList) {
                    if (ci.menu.name.equals(item.name)) {
                        ci.count++;
                        found = true;
                        break;
                    }
                }
                if (!found) cartList.add(new CartItem(item, 1));
                item.stock--;
            }
        }
        return "<html><script>location.href='/kiosk';</script></html>";
    }

    @GetMapping("/checkout")
    public String checkout() {
        if (cartList.isEmpty()) {
            return "<html><script>alert('장바구니가 비어 있습니다!'); location.href='/kiosk';</script></html>";
        }
        lastOrderHistory.clear();
        int paid = 0;
        for (CartItem ci : cartList) {
            int itemTotal = ci.menu.price * ci.count;
            paid += itemTotal;
            lastOrderHistory.add(ci.menu.name + " (" + ci.count + "개) - " + itemTotal + "원");
            if (ci.menu.name.contains("김치찌개")) pork.deduct(150.0 * ci.count);
        }
        totalSales += paid;
        ledgerLogs.add("키오스크 매출 발생: +" + paid + "원");
        cartList.clear();
        return "<html><script>alert('결제가 완료되었습니다!'); location.href='/receipt';</script></html>";
    }

    // 결제 내역 및 상세 확인 페이지 (NEW!)
    @GetMapping("/receipt")
    public String receiptPage() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>주문 내역</title>")
          .append("<style>body { font-family: sans-serif; background: #f4f7f6; padding: 30px; text-align: center; }")
          .append(".box { background: white; max-width: 400px; margin: 0 auto; border-radius: 10px; padding: 25px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); text-align: left; }")
          .append(".btn { background: #3498db; color: white; padding: 8px 15px; border-radius: 4px; text-decoration: none; display: inline-block; font-weight: bold; }</style></head><body>")
          .append("<div class='box'>")
          .append("<h2 style='text-align:center; color:#2c3e50;'>📄 최근 주문/결제 내역</h2><hr>")
          .append("<ul>");

        if (lastOrderHistory.isEmpty()) {
            sb.append("<p style='color:#999; text-align:center;'>최근 결제 내역이 없습니다.</p>");
        } else {
            for (String history : lastOrderHistory) {
                sb.append("<li>").append(history).append("</li>");
            }
        }
        sb.append("</ul></div><br><a href='/kiosk' class='btn'>🖥️ 키오스크 메인으로 돌아가기</a></body></html>");
        return sb.toString();
    }


    // ==========================================
    // 📱 [파트 2] 사장님 관리자 대시보드 (디렉토리 구조)
    // ==========================================
    
    // 1. 관리자 홈 (디렉토리 허브)
    @GetMapping("/manager")
    public String managerMain() {
        return "<html><head><meta charset='UTF-8'><title>관리자 메인</title>" +
               "<style>body { font-family: sans-serif; background: #f4f7f6; padding: 40px; text-align: center; }" +
               ".box { background: white; max-width: 450px; margin: 0 auto; border-radius: 10px; padding: 30px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); }" +
               ".menu-btn { display: block; background: #2c3e50; color: white; padding: 12px; margin: 10px 0; border-radius: 6px; text-decoration: none; font-weight: bold; }" +
               ".menu-btn:hover { background: #34495e; }</style></head><body>" +
               "<div class='box'>" +
               "<h1>📱 점주용 통합 관리 홈</h1><hr style='margin:20px 0;'>" +
               "<a href='/manager/ledger' class='menu-btn'>💰 매출 및 가계부 관리</a>" +
               "<a href='/manager/inventory' class='menu-btn'>🥩 식자재 및 재고 관리</a>" +
               "<a href='/manager/menu' class='menu-btn'>➕ 메뉴 등록 및 관리</a>" +
               "<a href='/manager/staff' class='menu-btn'>👥 직원 관리 및 급여 정산</a>" +
               "</div><br><a href='/kiosk' style='color:#7f8c8d; text-decoration:none;'>🖥️ 키오스크 화면으로 가기</a></body></html>";
    }

    // 2. [디렉토리 1] 매출 및 가계부 관리
    @GetMapping("/manager/ledger")
    public String managerLedger() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>매출 관리</title></head>")
          .append("<body style='font-family:sans-serif; background:#f4f7f6; padding:30px; text-align:center;'>")
          .append("<div style='background:white; max-width:450px; margin:0 auto; border-radius:10px; padding:25px; box-shadow:0 4px 10px rgba(0,0,0,0.1); text-align:left;'>")
          .append("<h2>💰 매출 및 가계부 관리</h2><hr>")
          .append("<p>총 매출액: <b style='color:#e74c3c; font-size:18px;'>").append(totalSales).append("원</b></p>")
          .append("<h3>실시간 가계부 로그</h3><ul>");
        for (String log : ledgerLogs) {
            sb.append("<li style='font-size:12px; color:#555;'>").append(log).append("</li>");
        }
        sb.append("</ul></div><br><a href='/manager' style='color:#3498db; text-decoration:none;'>🔙 관리자 홈으로</a></body></html>");
        return sb.toString();
    }

    // 3. [디렉토리 2] 식자재 및 재고 관리
    @GetMapping("/manager/inventory")
    public String managerInventory() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>재고 관리</title></head>")
          .append("<body style='font-family:sans-serif; background:#f4f7f6; padding:30px; text-align:center;'>")
          .append("<div style='background:white; max-width:450px; margin:0 auto; border-radius:10px; padding:25px; box-shadow:0 4px 10px rgba(0,0,0,0.1); text-align:left;'>")
          .append("<h2>🥩 식자재 및 재고 관리</h2><hr>")
          .append("<p><b>").append(pork.name).append(" 재고:</b> ").append(pork.currentStock).append("g / ").append(pork.maxStock).append("g</p>");

        if (pork.currentStock < 150) {
            sb.append("<p style='color:red; font-weight:bold;'>⚠️ 경고: 재고가 부족합니다!</p>")
              .append("<a href='/add-pork' style='background:#27ae60; color:white; padding:8px 12px; text-decoration:none; border-radius:4px; display:inline-block;'>고기 200g 보충하기</a>");
        }
        sb.append("</div><br><a href='/manager' style='color:#3498db; text-decoration:none;'>🔙 관리자 홈으로</a></body></html>");
        return sb.toString();
    }

    @GetMapping("/add-pork")
    public String addPork() {
        pork.add(200.0);
        ledgerLogs.add("식자재(돼지고기) 200g 보충");
        return "<html><script>alert('보충 완료!'); location.href='/manager/inventory';</script></html>";
    }

    // 4. [디렉토리 3] 메뉴 등록 및 관리
    @GetMapping("/manager/menu")
    public String managerMenu() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>메뉴 관리</title></head>")
          .append("<body style='font-family:sans-serif; background:#f4f7f6; padding:30px; text-align:center;'>")
          .append("<div style='background:white; max-width:450px; margin:0 auto; border-radius:10px; padding:25px; box-shadow:0 4px 10px rgba(0,0,0,0.1); text-align:left;'>")
          .append("<h2>➕ 새 메뉴 등록</h2><hr>")
          .append("<form action='/add-menu' method='get'>")
          .append("이름: <input type='text' name='name' required style='width:100%; margin:5px 0 10px 0;'><br>")
          .append("설명: <input type='text' name='description' required style='width:100%; margin:5px 0 10px 0;'><br>")
          .append("칼로리: <input type='number' name='calories' required style='width:100%; margin:5px 0 10px 0;'><br>")
          .append("가격: <input type='number' name='price' required style='width:100%; margin:5px 0 10px 0;'><br>")
          .append("초기 재고: <input type='number' name='stock' required style='width:100%; margin:5px 0 15px 0;'><br>")
          .append("<button type='submit' style='background:#2980b9; color:white; width:100%; padding:10px; border:none; border-radius:4px; font-weight:bold;'>메뉴 등록</button>")
          .append("</form></div><br><a href='/manager' style='color:#3498db; text-decoration:none;'>🔙 관리자 홈으로</a></body></html>");
        return sb.toString();
    }

    @GetMapping("/add-menu")
    public String addMenu(@RequestParam String name, @RequestParam String description, @RequestParam int calories, @RequestParam int price, @RequestParam int stock) {
        menuList.add(new MenuItem(name, description, calories, price, stock));
        ledgerLogs.add("새 메뉴 등록: " + name);
        return "<html><script>alert('메뉴 등록 완료!'); location.href='/manager/menu';</script></html>";
    }

    // 5. [디렉토리 4] 직원 관리 및 급여 정산
    @GetMapping("/manager/staff")
    public String managerStaff() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>직원 관리</title></head>")
          .append("<body style='font-family:sans-serif; background:#f4f7f6; padding:30px; text-align:center;'>")
          .append("<div style='background:white; max-width:480px; margin:0 auto; border-radius:10px; padding:25px; box-shadow:0 4px 10px rgba(0,0,0,0.1); text-align:left;'>")
          .append("<h2>👥 직원 관리 및 급여 정산</h2><hr>")
          .append("<table border='1' style='width:100%; border-collapse:collapse; font-size:13px; text-align:center; margin-bottom:15px;'>")
          .append("<tr style='background:#eee;'><th>직원명</th><th>시급</th><th>근무시간</th><th>급여</th></tr>");

        for (Staff s : staffList) {
            sb.append("<tr><td>").append(s.name).append("</td><td>").append(s.hourlyRate).append("원</td><td>").append(s.workHours).append("시간</td><td><b style='color:blue;'>").append(s.calculateSalary()).append("원</b></td></tr>");
        }
        sb.append("</table>")
          .append("<h3>신규 직원 등록</h3>")
          .append("<form action='/add-staff' method='get'>")
          .append("이름: <input type='text' name='name' required style='width:100%; margin:5px 0 10px 0;'><br>")
          .append("시급: <input type='number' name='hourlyRate' required style='width:100%; margin:5px 0 10px 0;'><br>")
          .append("근무시간: <input type='number' name='workHours' required style='width:100%; margin:5px 0 15px 0;'><br>")
          .append("<button type='submit' style='background:#e67e22; color:white; width:100%; padding:10px; border:none; border-radius:4px; font-weight:bold;'>직원 등록</button>")
          .append("</form></div><br><a href='/manager' style='color:#3498db; text-decoration:none;'>🔙 관리자 홈으로</a></body></html>");
        return sb.toString();
    }

    @GetMapping("/add-staff")
    public String addStaff(@RequestParam String name, @RequestParam int hourlyRate, @RequestParam int workHours) {
        staffList.add(new Staff(name, hourlyRate, workHours));
        ledgerLogs.add("직원 등록: " + name);
        return "<html><script>alert('직원 등록 완료!'); location.href='/manager/staff';</script></html>";
    }
}