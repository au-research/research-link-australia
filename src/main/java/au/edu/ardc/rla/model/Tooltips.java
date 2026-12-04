package au.edu.ardc.rla.model;

import java.util.List;

public class Tooltips {
    private List<Tooltip> tooltips;

    public List<Tooltip> getTooltips() {
        return tooltips;
    }

    public void setTooltips(List<Tooltip> tooltips) {
        this.tooltips = tooltips;
    }

    public String getTooltipForId(String id) {
        for (Tooltip tooltip : tooltips) {
            if (tooltip.getId().equals(id)) {
                return tooltip.getTip();
            }
        }
        return null; // Return null if tooltip not found for the given ID
    }

    public static class Tooltip {
        private String id;
        private String tip;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getTip() {
            return tip;
        }

        public void setTip(String tip) {
            this.tip = tip;
        }
    }
}
