import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        // 1. Создаем само окно
        JFrame window = new JFrame("'Pong' game, RGR, IVT-233, Revva Eugene");
        
        // 2. Создаем наш игровой холст
        GamePanel game = new GamePanel();
        
        // 3. Добавляем холст в окно
        window.add(game);
        
        // 4. Настраиваем поведение окна
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Закрыть процесс при закрытии окна
        window.setResizable(false);                            // Запрещаем менять размер (чтобы не сломать логику координат)
        window.pack();                                         // Подгоняем размер окна под размер GamePanel
        window.setLocationRelativeTo(null);                    // Центрируем окно на экране
        window.setVisible(true);                               // Показываем окно
    }
}