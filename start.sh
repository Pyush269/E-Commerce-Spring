#!/bin/bash

echo "🚀 E-Commerce Backend - Quick Start Script"
echo "=========================================="
echo ""
echo "Hey there! Let's get this show on the road! 🎪"
echo ""

# Check if MongoDB is running
echo "📦 Checking if MongoDB is chilling somewhere..."
if ! docker ps | grep -q mongodb 2>/dev/null; then
    echo "⚠️  MongoDB not found. Let's wake it up..."
    docker run -d -p 27017:27017 --name mongodb mongo:latest
    echo "✅ MongoDB is now vibing on port 27017"
else
    echo "✅ MongoDB is already awake and ready!"
fi

echo ""
echo "🎯 Alright, here's what you gotta do:"
echo ""
echo "📍 Terminal 1 - Fire up the Mock Payment Service:"
echo "   cd mock-payment-service"
echo "   ./mvnw spring-boot:run"
echo "   (This pretends to be a bank 🏦)"
echo ""
echo "📍 Terminal 2 - Launch the E-Commerce API:"
echo "   cd ecommerce-api"
echo "   ./mvnw spring-boot:run"
echo "   (This is where the magic happens ✨)"
echo ""
echo "⏰ Wait a minute for both apps to boot up, then..."
echo "   Test with Postman and watch the money roll in! 💰"
echo ""
echo "🌐 Your apps will be at:"
echo "   E-Commerce API: http://localhost:8080 (the main squeeze)"
echo "   Payment Service: http://localhost:8081 (money handler)"
echo ""
echo "📚 Don't forget to import: E-Commerce-API.postman_collection.json"
echo ""
echo "Now go make some virtual sales! 🛍️💸"
echo ""
