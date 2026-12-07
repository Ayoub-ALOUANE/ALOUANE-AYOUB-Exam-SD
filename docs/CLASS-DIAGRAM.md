# Diagramme de classes global

Les DTO HTTP et les exceptions de validation ne sont pas tous dessinés. Ils suivent le même découpage commande / événement / projection dans les deux services.

```mermaid
classDiagram
  class BeneficiaryAggregate {
    -String beneficiaryId
    -String nom
    -String prenom
    -String rib
    -PersonType type
    +BeneficiaryAggregate(CreateBeneficiaryCommand)
    +on(BeneficiaryCreatedEvent)
    -validateRibWithSimulatedService(String rib)
  }
  class CreateBeneficiaryCommand {
    +String beneficiaryId
    +String nom
    +String prenom
    +String rib
    +PersonType type
  }
  class BeneficiaryCreatedEvent {
    +String beneficiaryId
    +String nom
    +String prenom
    +String rib
    +PersonType type
  }
  class BeneficiaryEntity {
    +String beneficiaryId
    +String nom
    +String prenom
    +String rib
    +PersonType type
  }
  class BeneficiaryEventHandler {
    +on(BeneficiaryCreatedEvent)
  }
  class BeneficiaryQueryHandler {
    +handle(GetAllBeneficiariesQuery)
    +handle(GetBeneficiaryByIdQuery)
  }
  class TransferAggregate {
    -String transferId
    -String beneficiaryId
    -String sourceRib
    -BigDecimal amount
    -TransferType type
    -TransferStatus status
    +TransferAggregate(CreateTransferCommand)
    +handle(ExecuteTransferCommand)
    +handle(RejectTransferCommand)
    +handle(CancelTransferCommand)
    -assertAmount(BigDecimal)
    -assertSourceAccountCovers(String, BigDecimal)
    -assertTransition(TransferStatus)
  }
  class TransferEntity {
    +String transferId
    +String beneficiaryId
    +String sourceRib
    +BigDecimal amount
    +String description
    +Instant createdAt
    +TransferType type
    +TransferStatus status
  }
  class InstantTransferPolicy {
    +on(TransferCreatedEvent)
  }
  class ChatToolClient {
    +listBeneficiaries()
    +listTransfers()
  }

  BeneficiaryAggregate ..> CreateBeneficiaryCommand
  BeneficiaryAggregate ..> BeneficiaryCreatedEvent
  BeneficiaryEventHandler ..> BeneficiaryCreatedEvent
  BeneficiaryEventHandler --> BeneficiaryEntity
  BeneficiaryQueryHandler --> BeneficiaryEntity
  TransferAggregate ..> TransferEntity : projette via events
  InstantTransferPolicy ..> TransferAggregate : ExecuteTransferCommand après commit
  ChatToolClient ..> BeneficiaryQueryHandler : MCP lecture
  ChatToolClient ..> TransferEntity : MCP lecture
```
