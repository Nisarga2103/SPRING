package com.nisargas.webhook;

import org.springframework.stereotype.Service;

@Service
public class SqlSolverService {

    public String solveForRegNo(String regNo) {
        String digits = regNo.replaceAll("\\D+", "");
        if (digits.length() < 2) {
            return defaultQuery();
        }
        int lastTwo = Integer.parseInt(digits.substring(digits.length() - 2));
        if (lastTwo % 2 == 1) {
            return questionOneQuery();
        } else {
            return questionTwoQuery();
        }
    }

    private String questionOneQuery() {
        return "SELECT employee_id, first_name, last_name FROM employees WHERE salary > (SELECT AVG(salary) FROM employees);";
    }

    private String questionTwoQuery() {
        return "SELECT customer_id, COUNT(*) AS order_count FROM orders GROUP BY customer_id HAVING COUNT(*) > 5;";
    }

    private String defaultQuery() {
        return "SELECT 1;";
    }
}
