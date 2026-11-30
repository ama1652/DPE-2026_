// Verantwortlich: Saifudin Mohammadi
// Meldet den Test-Konnektor unter der ID "http-connector" an (über META-INF/services).
import org.camunda.connect.spi.Connector;
import org.camunda.connect.spi.ConnectorProvider;

public class TestHttpConnectorProvider implements ConnectorProvider {
  @Override
  public String getConnectorId() {
    return "http-connector";
  }

  @Override
  public Connector<?> createConnectorInstance() {
    return new TestHttpConnector();
  }
}
