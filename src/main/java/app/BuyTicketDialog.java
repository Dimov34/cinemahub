package app;

import com.formdev.flatlaf.FlatLightLaf;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class BuyTicketDialog {

    public static boolean show(JFrame parent, Connect db, User user, Screening s) {
        if (user == null) {
            JOptionPane.showMessageDialog(parent, "Влезте в профила си, за да купите билет.",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            HallRepository hallRepo = new HallRepository(db);
            TicketRepository ticketRepo = new TicketRepository(db);

            Hall hall = hallRepo.findById(s.getHallId());
            if (hall == null) {
                JOptionPane.showMessageDialog(parent, "Залата на тази прожекция не е намерена.",
                        "Грешка", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            ArrayList<String> taken = ticketRepo.loadTakenSeats(s.getId());
            if (taken.size() >= hall.getTotalSeats()) {
                JOptionPane.showMessageDialog(parent, "Няма свободни места за тази прожекция.",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
            JComboBox<String> cmbRow = new JComboBox<>();
            for (int i = 0; i < hall.getRowsCount(); i++) {
                cmbRow.addItem(letters.substring(i, i + 1));
            }

            JComboBox<Integer> cmbSeat = new JComboBox<>();
            for (int i = 1; i <= hall.getSeatsPerRow(); i++) {
                cmbSeat.addItem(i);
            }
            String takenText = "няма";
            if (!taken.isEmpty()) {
                takenText = "";
                for (String place : taken) {
                    takenText += place + " ";
                }
            }

            Object[] fields = {
                "Филм: " + s.getMovieTitle(),
                "Прожекция: " + s.getDate() + " " + s.getTime() + " · " + s.getHallName(),
                "Цена: " + String.format("%.2f €", s.getPrice()),
                "Заети места: " + takenText,
                "Ред:", cmbRow,
                "Място:", cmbSeat
            };
            String row;
            int seat;
            while (true) {
                int answer = JOptionPane.showConfirmDialog(parent, fields, "Купуване на билет",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (answer != JOptionPane.OK_OPTION) {
                    return false;
                }
                row = (String) cmbRow.getSelectedItem();
                seat = (Integer) cmbSeat.getSelectedItem();
                if (!taken.contains(row + seat)) {
                    break;
                }
                JOptionPane.showMessageDialog(parent, "Място " + row + seat + " е заето. Изберете друго.",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
            }
            int confirm = JOptionPane.showConfirmDialog(parent,
                    "Купувате място " + row + seat + " за " + String.format("%.2f €", s.getPrice()) + "?",
                    "Потвърждение", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return false;
            }

            Ticket ticket = new Ticket(user.getId(), s.getId(), row, seat, s.getPrice(), null);
            ticketRepo.insert(ticket);

            UserRepository userRepo = new UserRepository(db);
            userRepo.addPoints(user.getId(), 10);
            user.setPoints(user.getPoints() + 10);

            JOptionPane.showMessageDialog(parent,
                    "Билетът е купен успешно!\nМясто: " + row + seat + "\nПолучихте 10 точки.");
            return true;
            
        } catch (SQLException ex) {
            if (ex.getMessage().contains("UNIQUE")) {
                JOptionPane.showMessageDialog(parent, "Това място току-що беше купено. Опитайте отново.",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parent, "Грешка с базата:\n" + ex.getMessage(),
                        "Грешка", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }
    //Test main
    public static void main(String[] args) throws SQLException {
        FlatLightLaf.setup();
        javax.swing.UIManager.put("Button.arc", 12);
        javax.swing.UIManager.put("Component.arc", 12);
        javax.swing.UIManager.put("TextComponent.arc", 12);

        Connect db = new Connect();
        User user = new User(2, "Иван Петров", "ivan.petrov@abv.bg", "ivan", "user", 60);
        Screening s = new Screening(7, 3, 1, "2026-12-14", "14:40", 14.50, "Код: Орион", "Зала 1", 2);
        boolean bought = show(null, db, user, s);
        System.out.println("Купен: " + bought);
        User fromDb = new UserRepository(db).login("ivan", "1234".toCharArray());
        System.out.println("Точки в базата: " + fromDb.getPoints());
    }
}
