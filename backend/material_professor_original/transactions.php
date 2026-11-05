<?php

header("Content-Type: application/json");

// conexão com banco
require_once "conection.php";

// verifica erro de conexão
if ($conn->connect_error) {

    http_response_code(500);

    echo json_encode([
        "error" => "Erro conexão banco"
    ]);

    exit;
}

// query
$sql = "
SELECT
    id,
    description,
    amount,
    date,
    type
FROM transactions
ORDER BY date DESC
";

// executa query
$result = $conn->query($sql);

// array final
$transactions = [];

// percorre resultados
while ($row = $result->fetch_assoc()) {

    $transactions[] = [
        "id" => (int) $row["id"],
        "description" => $row["description"],
        "amount" => (double) $row["amount"],
        "date" => str_replace(" ", "T", $row["date"]),
        "type" => $row["type"]
    ];
}

// retorna json
echo json_encode($transactions);

// fecha conexão
$conn->close();