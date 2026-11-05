<?php

$host = "localhost";
$user = "root";
$password = "";
$database = "transactions";

$conn = new mysqli(
    $host,
    $user,
    $password,
    $database
);

if ($conn->connect_error) {

    http_response_code(500);

    echo json_encode([
        "error" => "Erro conexão banco"
    ]);

    exit;
}