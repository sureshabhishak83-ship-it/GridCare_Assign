public class Crew {

    private final String id;
        private final String name;
        private String base;

        private boolean onDuty = true;
        private String faultId;

        Crew(String id, String name, String base) {
            this.id = id;
            this.name = name;
            this.base = base;
        }

        public String id() {
            return id;
        }

        public String name() {
            return name;
        }

        public String base() {
            return base;
        }

        public boolean onDuty() {
            return onDuty;
        }

        public String faultId() {
            return faultId;
        }

        public boolean isBusy() {
            return faultId != null;
        }

        public boolean available() {
            return onDuty && !isBusy();
        }

        void setOnDuty(boolean value) {
            onDuty = value;
        }

        void moveTo(String newBase) {
            base = newBase;
        }

        void assign(String id) {
            faultId = id;
        }

        void release() {
            faultId = null;
        }

        @Override
        public String toString() {
            String status = isBusy()
                    ? "BUSY on " + faultId
                    : (onDuty ? "AVAILABLE" : "OFF DUTY");

            return id + "  " + name + "  /  " + base + "  /  " + status;
        }
}
