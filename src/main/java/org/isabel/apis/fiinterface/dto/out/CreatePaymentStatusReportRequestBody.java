package org.isabel.apis.fiinterface.dto.out;

public record CreatePaymentStatusReportRequestBody(
        Data data
) {


    public static record Data(
            String type,
            String lid,
            Attributes attributes
    ) {

        public Data(String lid, Attributes attributes) {
            this(
                    "paymentStatusReport",
                    lid,
                    attributes
            );
        }
    }

    public static record Attributes(
            String fileFormat,
            String reportDateTime,
            String content
    ) {}
}
