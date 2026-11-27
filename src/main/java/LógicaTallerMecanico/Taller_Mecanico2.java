/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package LógicaTallerMecanico;

import PresentacionTallerMecanico.Login;
import javax.swing.SwingUtilities;
public class Taller_Mecanico2 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}
