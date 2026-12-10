package jobsheet.jobsheet14.src.experiments.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * One label/field row, shared by the four forms. GridBagLayout inside every
 * frame would repeat the same constraints four times for no gain.
 */
public final class FormRow {

    private static final int LABEL_WIDTH = 150;

    private FormRow() {
    }

    public static JPanel of(String text, JComponent field) {
        JLabel label = new JLabel(text);
        label.setPreferredSize(new Dimension(LABEL_WIDTH, label.getPreferredSize().height));
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBorder(new EmptyBorder(0, 12, 0, 12));
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }
}
